$m2 = "$env:USERPROFILE\.m2\repository"
$cp = "$m2\org\xerial\sqlite-jdbc\3.45.3.0\sqlite-jdbc-3.45.3.0.jar;$m2\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar"
$out = "target\classes"
New-Item -ItemType Directory -Force $out | Out-Null
$files = Get-ChildItem -Recurse src\main\java -Filter *.java | ForEach-Object { $_.FullName }
javac -cp $cp -d $out $files
if ($?) { java -cp "$out;$cp" edu.icu.Main }
