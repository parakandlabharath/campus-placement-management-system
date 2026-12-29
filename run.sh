#!/bin/sh
set -e
mkdir -p out
javac -cp 'lib/*' -d out src/com/codegnan/app/cpms/Main.java
java -cp 'out:lib/*' com.codegnan.app.cpms.Main
