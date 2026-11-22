# Source this in WSL before a Gradle build or adb: `. tools/wsl-env.sh`
export JAVA_HOME="$HOME/.local/jdk"
export ANDROID_HOME="$HOME/opt/android-sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/build-tools/34.0.0:$PATH"
