package framework;
import java.io.*; import java.nio.charset.StandardCharsets; import java.util.Properties;
public final class Config { private static final Properties P=load(); private Config(){}
  private static Properties load(){ try(var in=Config.class.getResourceAsStream("/config.properties")){ if(in==null) throw new IllegalStateException("config.properties not found"); var p=new Properties(); p.load(new InputStreamReader(in,StandardCharsets.UTF_8)); return p; }catch(IOException e){ throw new UncheckedIOException(e); } }
  public static String get(String k){ String v=System.getProperty(k,P.getProperty(k)); if(v==null||v.isBlank()) throw new IllegalStateException("Missing setting: "+k); return v.trim(); } }
