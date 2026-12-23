V=$1; O=o/$V; mkdir -p $O/c $O/s; CP=$(cat cp/$V.txt)
J=$(echo "$CP" | tr ':' '\n' | grep "/testng/$V/"); 
echo "$V jar class $(unzip -p "$J" org/testng/TestNG.class | od -An -tu1 -j7 -N1 | tr -d ' ') libs: $(echo "$CP" | tr ':' '\n' | grep -v "/testng/$V/" | xargs -r -n1 basename | paste -sd' ')" > $O/jar.txt
for f in since/*.java; do n=$(basename $f .java); if javac -nowarn -proc:none -cp "$CP" -d $O/s $f > $O/s/$n.log 2>&1; then echo "$n ok"; else echo "$n no"; fi; done > $O/since.txt
JU=junit/junit.jar:junit/hamcrest.jar
for f in Log Retry; do javac -nowarn -proc:none -cp "$CP" -d $O/c src/$f.java 2>/dev/null; done
{ for c in ARetryPass BNoRows CThrows DMismatch ERowsRetry GBefore HOrder KTimeout LAsserts POne PIter PIterObj PStream; do echo "--- $c"; if javac -nowarn -proc:none -cp "$O/c:$CP" -d $O/c src/$c.java 2>/dev/null; then timeout 30 java -cp "$O/c:$CP" org.testng.TestNG -d rep/$V/$c -testclass $c 2>&1 | grep -vE "^\s*(at |$|=====|Default Suite|Command line|SLF4J|\.\.\. )" | cut -c1-220 | head -40; echo "exit ${PIPESTATUS[0]}"; else echo "does not compile"; fi; done
javac -nowarn -proc:none -cp "$CP:$JU" -d $O/c src/MXml.java src/J4.java
for x in http https none partrue bsh typo badtag xsd junit; do echo "--- xml $x"; timeout 30 java -cp "$O/c:$CP:$JU" org.testng.TestNG -d rep/$V/$x xml/$x.xml 2>&1 | grep -vE "^\s*(at |$|=====|SLF4J)" | cut -c1-260 | head -10; echo "exit ${PIPESTATUS[0]}"; done; } > $O/run.txt 2>&1
