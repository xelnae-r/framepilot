#!/bin/sh
# Testet jede Version aus versions.txt nacheinander im unsichtbaren Spiel, mit und ohne Sodium.
# Aufruf: ./test-versions.sh [version oder version:vanilla oder version:sodium ...]
# RUN_ROOT: kurzer Ordner für die Spieldaten, falls der Projektpfad zu lang ist.
mkdir -p build/selftest
versions=${*:-$(grep -v '^#' versions.txt | cut -d'|' -f1)}
failed=0
for entry in $versions; do
	mc=${entry%%:*}
	modes=${entry#"$mc"}
	modes=${modes#:}
	for mode in ${modes:-vanilla sodium}; do
		log="build/selftest/$mc-$mode.log"
		option=""
		[ "$mode" = sodium ] && option="-Psodium"
		timeout 240 ./gradlew ":mc$mc:runSelftest" "-Pmc=$mc" -Pquick $option ${RUN_ROOT:+"-PrunRoot=$RUN_ROOT"} --console=plain > "$log" 2>&1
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
