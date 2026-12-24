#!/bin/sh
# Testet jede Version aus versions.txt nacheinander im unsichtbaren Spiel, mit und ohne Sodium.
# Aufruf: ./test-versions.sh [version ...]
mkdir -p build/selftest
versions=${*:-$(grep -v '^#' versions.txt | cut -d'|' -f1)}
failed=0
for mc in $versions; do
	for mode in vanilla sodium; do
		log="build/selftest/$mc-$mode.log"
		option=""
		[ "$mode" = sodium ] && option="-Psodium"
		timeout 240 ./gradlew ":mc$mc:runSelftest" "-Pmc=$mc" -Pquick $option --console=plain > "$log" 2>&1
		if grep -q "SELFTEST PASSED" "$log"; then
			result=ok
		else
			result=FEHLER
			failed=1
		fi
		echo "$mc $mode $result $(grep -o 'gain=[0-9.-]*' "$log" | cut -d. -f1)%"
	done
done
exit $failed
