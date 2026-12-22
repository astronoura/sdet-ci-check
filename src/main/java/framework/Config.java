package framework;
import java.io.*; import java.nio.charset.StandardCharsets; import java.util.*;
public final class Config { private static final Properties P=load(); private Config(){}
  private static Properties load(){ try(var in=Config.class.getResourceAsStream("/config.properties")){ if(in==null) throw new IllegalStateException("config.properties not found"); var p=new Properties(); p.load(new InputStreamReader(in,StandardCharsets.UTF_8)); return p; }catch(IOException e){ throw new UncheckedIOException(e); } }
  public static String get(String k){ return find(k).orElseThrow(()->new IllegalStateException("Missing setting: "+k)); }
  /** A setting that may be missing, like gridUrl. */
  public static Optional<String> find(String k){ String v=System.getProperty(k,P.getProperty(k)); return v==null||v.isBlank()?Optional.empty():Optional.of(v.trim()); } }
