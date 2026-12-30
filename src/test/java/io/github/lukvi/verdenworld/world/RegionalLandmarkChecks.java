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
                "verfaeg","villaes","rodi","hjam","porto_jord","muzaloth","templo_casthiel","intersecao_rios",
                "tortuga","barba_douro","manari","bahabas","sodom","norona","ilhabela","golfo_davy","estaleiro_sancarib"}) covered.add(id);  // povoados de Maariz (MaarizStructures)
        if(terrain.byId.size()!=67 || covered.size()!=67 || !covered.containsAll(terrain.byId.keySet()))
            throw new AssertionError("Cobertura física incompleta do atlas: "+covered.size()+"/"+terrain.byId.size());
        int minX=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE;
        for(Location loc:terrain.locations){
            minX=Math.min(minX,loc.x);minZ=Math.min(minZ,loc.z);
            maxX=Math.max(maxX,loc.x);maxZ=Math.max(maxZ,loc.z);
        }
        int[] emitted={0};
        RegionalLandmarkStructures.render(terrain,minX-256,minZ-256,maxX+256,maxZ+256,
                (x,y,z,block)->emitted[0]++);
        if(emitted[0]<400)throw new AssertionError("Os 41 marcos regionais precisam emitir pelo menos 400 colocações: "+emitted[0]);
        System.out.println("RegionalLandmarkChecks: 67/67 pontos do atlas cobertos; "+ids.length+" marcos regionais emitiram "+emitted[0]+" colocações.");
    }
}
