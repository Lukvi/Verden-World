package io.github.lukvi.verdenworld.core;
import java.util.HashSet;
import java.util.Set;
public final class VisualDesignCatalogChecks {
 public static void main(String[] args){
  var all=VisualDesignCatalog.all(); check(all.size()==1000,"exactly 1000");
  Set<String> ids=new HashSet<>(), combos=new HashSet<>();
  for(var e:all){check(ids.add(e.id()),"duplicate id");check(e.subject()!=null&&!e.subject().isBlank(),"subject");
   check(e.brief().length()>40,"brief");check(e.status().equals(VisualDesignCatalog.SPECIFICATION_ONLY),"honest state");
   combos.add(e.category()+"|"+e.subject()+"|"+e.treatment());}
  check(combos.size()==1000,"unique combinations");
  check(VisualDesignCatalog.inCategory("architecture").size()==50,"architecture");
  check(VisualDesignCatalog.inCategory("furniture").size()==50,"furniture");
  check(VisualDesignCatalog.inCategory("architecture").get(0).categoryLabel().equals("Arquitetura"),"localized label");
  check(VisualDesignCatalog.inCategory("magic").size()==50,"magic");
  check(VisualDesignCatalog.byId("architecture_0001")!=null,"lookup");
  check(VisualDesignCatalog.byId("missing")==null,"missing lookup");
  System.out.println("VisualDesignCatalogChecks: 1000 unique visual briefs OK");
 }
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
}