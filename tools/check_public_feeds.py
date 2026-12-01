"""Check public Atom XML compatibility and rejection of external entities on a desktop JDK."""
from pathlib import Path
import os,subprocess,tempfile
ROOT=Path(__file__).resolve().parent.parent
jdk=Path(os.environ['JAVA_HOME'])/'bin'
ext='.exe' if os.name=='nt' else ''
with tempfile.TemporaryDirectory(prefix='tv-feed-check-') as out:
    subprocess.run([str(jdk/('javac'+ext)),'-encoding','UTF-8','-d',out,str(ROOT/'app/src/io/freemytv/PublicFeedXml.java'),str(ROOT/'tools/PublicFeedXmlCheck.java')],check=True)
    subprocess.run([str(jdk/('java'+ext)),'-cp',out,'io.freemytv.PublicFeedXmlCheck'],check=True)
