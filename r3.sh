V=$1; O=o3/$V; mkdir -p $O r/cp; mvn -B -q -ntp -f pom-cp.xml -Dv=$V dependency:build-classpath -Dmdep.outputFile=$PWD/r/cp/$V.txt; CP=$(cat r/cp/$V.txt); G=$V; [ "$V" = 7.13.0 ] && G=v7.13.0
javac -nowarn -proc:none -cp "$CP" -d $O r3/all/*.java 2>&1 | grep error; run() { timeout 8 java -cp "$O:$CP" org.testng.TestNG -d rep/$V "$@" 2>&1 | grep -vE "^\s*(at |$|=====|Default Suite|Command line|SLF4J|\.\.\. )" | cut -c1-200 | head -${N:-14}; }
{ for d in old new; do echo "--- transformer $d"; if javac -nowarn -proc:none -cp "$O:$CP" -d $O r3/$d/T.java 2>$O/err.txt; then run -testclass Flaky -listener T; else echo "  doesn't compile: $(grep -m1 error $O/err.txt | sed 's/.*error: //') $(grep -m1 symbol: $O/err.txt)"; fi; done
echo "--- set without a check"; run -testclass Flaky -listener T2
echo "--- groups=smoke, alwaysRun"; run -testclass Grp -groups smoke; echo "--- groups=smoke, plain"; run -testclass GrpPlain -groups smoke
echo "--- a failed BeforeClass"; run -testclass ClassFails; echo "--- plain AfterMethod after a failed test"; run -testclass AfterFail; echo "--- plain AfterMethod after a failed set-up"; run -testclass AfterSetup
echo "--- login fails, cart depends (other class)"; run -testclass LoginTest,CartTest; } > r3-$V.txt 2>&1
