#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out src/noel/*.java
exec java -Xms8m -Xmx96m -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out noel.Main "$@"
