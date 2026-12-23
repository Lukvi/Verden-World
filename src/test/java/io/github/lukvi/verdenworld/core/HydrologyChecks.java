package io.github.lukvi.verdenworld.core;
import java.nio.file.Path;
/** Verifica que a Interseção dos Rios seja uma confluência real, não um lago isolado. */
public final class HydrologyChecks {
 public static void main(String[] args) throws Exception {
  VerdenTerrain terrain=VerdenTerrain.loadFromDir(Path.of(args[0]));
  Column center=terrain.sample(0,0);
  if(!center.river||center.water==Column.NO_WATER) throw new AssertionError("a Interseção dos Rios não contém água de rio");
  int[][] branches={{-400,-4200},{-400,-1000},{2000,1000},{600,11400},{-7400,6000}};
  for(int[] p:branches){Column c=terrain.sample(p[0],p[1]);if(!c.river||c.water==Column.NO_WATER)throw new AssertionError("braço fluvial sem canal em "+p[0]+","+p[1]);}
  long connected=terrain.riverInfos().stream().filter(r->java.util.Arrays.stream(r.xs).anyMatch(x->x==0)&&java.util.Arrays.stream(r.zs).anyMatch(z->z==0)).count();
  if(connected<5)throw new AssertionError("menos de cinco cursos conectados: "+connected);
  System.out.println("HydrologyChecks: confluência com cinco cursos e água nos cinco braços OK.");
 }
}