#!/bin/sh
BASEDIR=$(cd "$(dirname "$0")"; pwd -P)

WRAPPER_JAR="$BASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

if [ ! -f "$WRAPPER_JAR" ]; then
  echo "Maven Wrapper jar not found at $WRAPPER_JAR" >&2
  exit 1
fi

exec java ${MAVEN_OPTS} "-Dmaven.multiModuleProjectDirectory=$BASEDIR" -classpath "$WRAPPER_JAR" "$WRAPPER_LAUNCHER" "$@"

