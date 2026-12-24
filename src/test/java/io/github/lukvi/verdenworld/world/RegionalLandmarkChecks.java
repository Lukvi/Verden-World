package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Garante cobertura do atlas além das capitais e cidades já construídas. */
public final class RegionalLandmarkChecks {
    private RegionalLandmarkChecks() { }
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain=VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        String[] ids=RegionalLandmarkStructures.landmarkIds();
        if(ids.length!=41||RegionalLandmarkStructures.featureCount()!=41)
            throw new AssertionError("O catálogo deve cobrir os 41 marcos regionais pendentes.");
        Set<String> unique=new HashSet<>();
        for(String id:ids){
            if(!unique.add(id))throw new AssertionError("Marco duplicado no catálogo: "+id);
            if(!terrain.byId.containsKey(id))throw new AssertionError("Marco ausente do atlas: "+id);
        }
        Set<String> covered=new HashSet<>(unique);
        for(String id:new String[]{"jord","nagdaar","flerin","veroogh","montainezz","geerd","hyjnottir","hejury","okse",
                "verfaeg","villaes","rodi","hjam","porto_jord","muzaloth","templo_casthiel","intersecao_rios"}) covered.add(id);
        if(terrain.byId.size()!=58 || covered.size()!=58 || !covered.containsAll(terrain.byId.keySet()))
            throw new AssertionError("Cobertura física incompleta do atlas: "+covered.size()+"/"+terrain.byId.size());
        int emitted=0;
        for(String id:new String[]{"oerr","suttbahr","juttok"}){
            Location loc=terrain.byId.get(id);
            int[] count={0};
            RegionalLandmarkStructures.render(terrain,loc.x-128,loc.z-128,loc.x+128,loc.z+128,
                    (x,y,z,block)->count[0]++);
            emitted=Math.max(emitted,count[0]);
        }
        if(emitted<80)throw new AssertionError("Os povoados menores não receberam estruturas suficientes: "+emitted);
        System.out.println("RegionalLandmarkChecks: 58/58 pontos do atlas cobertos; "+ids.length+" marcos regionais e "+emitted+" colocações no maior povoado de validação.");
    }
}
