#!/usr/bin/env python3
"""Fake Gemini for the Vaarta emulator test. Stdlib only: TLS + REST generateContent + live WebSocket.
Run on the emulator host. Log: /tmp/fake.log (JSON lines). Mode file /tmp/fake-mode: ok | maxtokens."""
import base64, hashlib, json, os, socket, ssl, struct, threading, time

LOG = "/tmp/fake.log"
HERE = os.path.dirname(os.path.abspath(__file__))
lock = threading.Lock()
state = {"translate_calls": 0, "failed_once": False, "sessions": 0}


def log(**kw):
    kw["t"] = round(time.time(), 2)
    with lock, open(LOG, "a") as f:
        f.write(json.dumps(kw, ensure_ascii=False) + "\n")


def mode():
    try:
        return open("/tmp/fake-mode").read().strip()
    except OSError:
        return "ok"


def read_http(conn):
    buf = b""
    while b"\r\n\r\n" not in buf:
        d = conn.recv(65536)
        if not d:
            return None, None, b""
        buf += d
    head, rest = buf.split(b"\r\n\r\n", 1)
    lines = head.decode().split("\r\n")
    hdr = {l.split(":", 1)[0].lower(): l.split(":", 1)[1].strip() for l in lines[1:] if ":" in l}
    return lines[0], hdr, rest


def recv_n(conn, n):
    b = b""
    while len(b) < n:
        d = conn.recv(n - len(b))
        if not d:
            raise EOFError
        b += d
    return b


def ws_read(conn):
    h = recv_n(conn, 2)
    op, ln = h[0] & 0x0F, h[1] & 0x7F
    if ln == 126:
        ln = struct.unpack(">H", recv_n(conn, 2))[0]
    elif ln == 127:
        ln = struct.unpack(">Q", recv_n(conn, 8))[0]
    mask = recv_n(conn, 4) if h[1] & 0x80 else b""
    data = recv_n(conn, ln)
    if mask:
        data = bytes(b ^ mask[i % 4] for i, b in enumerate(data))
    return op, data


def ws_send(conn, op, data=b""):
    n = len(data)
    hdr = bytes([0x80 | op])
    hdr += bytes([n]) if n < 126 else (b"\x7e" + struct.pack(">H", n) if n < 65536 else b"\x7f" + struct.pack(">Q", n))
    conn.sendall(hdr + data)


def ws_text(conn, obj):
    ws_send(conn, 1, json.dumps(obj, ensure_ascii=False).encode())


def final(text):
    return {"serverContent": {"inputTranscription": {"text": text}}}


def live(conn, rest):
    state["sessions"] += 1
    sid = state["sessions"]
    log(ev="ws_open", session=sid)
    audio = 0
    sent = False
    try:
        while True:
            op, data = ws_read(conn)
            if op == 8:
                log(ev="ws_close_by_client", session=sid, audio_blocks=audio)
                ws_send(conn, 8, b"\x03\xe8")
                return
            if op == 9:
                ws_send(conn, 10, data)
                continue
            if op != 1:
                continue
            m = json.loads(data)
            if "setup" in m:
                log(ev="ws_setup", session=sid, setup=m["setup"])
                ws_text(conn, {"setupComplete": {}})
            elif "realtimeInput" in m and "audio" in m["realtimeInput"]:
                audio += 1
                if audio == 10:
                    ws_text(conn, {"serverContent": {"interimInputTranscription": {"text": "namaste, interim wala text"}}})
                if audio == 20 and not sent and sid == 1:
                    sent = True
                    ws_text(conn, final("P1 नमस्ते, आज की मीटिंग शुरू करते हैं।"))
                    for i in range(2, 8):   # six ~10k-char paragraphs: forces 3 translation parts
                        ws_text(conn, final(f"P{i} " + ("यह एक लंबा वाक्य है। " * 500)))
                    log(ev="finals_sent", session=sid)
                if audio == 20 and sid > 1:
                    ws_text(conn, final("P1 दूसरा सत्र: छोटा वाक्य।"))
            elif "realtimeInput" in m and m["realtimeInput"].get("audioStreamEnd"):
                log(ev="ws_audio_end", session=sid, audio_blocks=audio)
                ws_send(conn, 8, b"\x03\xe8")
                return
    except (EOFError, ConnectionError, ssl.SSLError):
        log(ev="ws_dropped", session=sid, audio_blocks=audio)


def rest(conn, line, hdr, rest_bytes):
    n = int(hdr.get("content-length", 0))
    body = rest_bytes
    while len(body) < n:
        body += conn.recv(n - len(body))
    j = json.loads(body)
    system = j["system_instruction"]["parts"][0]["text"]
    user = j["contents"][0]["parts"][0]["text"]
    cfg = j.get("generationConfig", {})
    kind = "translate" if system.startswith("Translate") else "summary"
    reply, code, why = None, 200, "STOP"
    if kind == "translate":
        state["translate_calls"] += 1
        # fail the 2nd translation call once: the app must retry it
        if state["translate_calls"] == 2 and not state["failed_once"]:
            state["failed_once"] = True
            code = 503
        paras = user.split("\n\n")
        reply = "\n\n".join("EN " + p.split(" ", 1)[0] + " english text" for p in paras)
    else:
        english = "Reply in English" in system
        reply = f"## Summary\n- Fake summary, {len(user)} chars in, english={english}\n## Next steps\n- [Rakesh] ship it (Friday)"
        if mode() == "maxtokens":
            why = "MAX_TOKENS"
    log(ev="rest", kind=kind, n=state["translate_calls"] if kind == "translate" else None, in_chars=len(user),
        max_out=cfg.get("maxOutputTokens"), code=code, finish=why, first=user[:30], key=line.split("key=")[-1].split(" ")[0])
    if code != 200:
        out = json.dumps({"error": {"code": code, "message": "fake overload"}}).encode()
        conn.sendall(b"HTTP/1.1 503 Service Unavailable\r\nContent-Type: application/json\r\nContent-Length: %d\r\nConnection: close\r\n\r\n" % len(out) + out)
        return
    out = json.dumps({"candidates": [{"content": {"parts": [{"text": reply}]}, "finishReason": why}]}).encode()
    conn.sendall(b"HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: %d\r\nConnection: close\r\n\r\n" % len(out) + out)


def handle(conn):
    try:
        line, hdr, rest_bytes = read_http(conn)
        if not line:
            return
        if hdr.get("upgrade", "").lower() == "websocket":
            acc = base64.b64encode(hashlib.sha1((hdr["sec-websocket-key"] + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").encode()).digest()).decode()
            conn.sendall(f"HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: {acc}\r\n\r\n".encode())
            live(conn, rest_bytes)
        else:
            rest(conn, line, hdr, rest_bytes)
    except Exception as e:  # noqa
        log(ev="error", err=repr(e))
    finally:
        try:
            conn.close()
        except OSError:
            pass


def main():
    ctx = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    ctx.load_cert_chain(os.path.join(HERE, "cert.pem"), os.path.join(HERE, "key.pem"))
    s = socket.socket()
    s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    s.bind(("0.0.0.0", 8443))
    s.listen(16)
    log(ev="listening")
    while True:
        c, _ = s.accept()
        try:
            c = ctx.wrap_socket(c, server_side=True)
        except (ssl.SSLError, OSError) as e:
            log(ev="tls_fail", err=repr(e))
            continue
        threading.Thread(target=handle, args=(c,), daemon=True).start()


if __name__ == "__main__":
    main()
