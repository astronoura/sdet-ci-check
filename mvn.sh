V=$1; D=m/$V; mkdir -p $D/src/test/java; cp mvn/pom.xml $D/; for c in Log Retry ARetryPass BNoRows CThrows DMismatch GBefore MXml; do cp src/$c.java $D/src/test/java/; done; cd $D
{ for c in ARetryPass BNoRows CThrows DMismatch GBefore; do echo "--- mvn $V $c"; mvn -B -ntp test -Dv=$V -Dtest=$c 2>&1 | grep -E "Tests run|BUILD|ERROR.*(login|No tests|Cannot)" | cut -c1-200 | tail -5; done
for x in http bsh typo; do echo "--- mvn $V xml $x"; mvn -B -ntp test -Dv=$V -Dx=$x 2>&1 | grep -E "ran$|Tests run|BUILD|Cannot find|No engine|ERROR.*xml" | cut -c1-220 | head -8; done; } > ../$V.txt
