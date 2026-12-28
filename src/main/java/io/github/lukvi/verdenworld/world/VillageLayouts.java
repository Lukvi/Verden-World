package io.github.lukvi.verdenworld.world;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.lukvi.verdenworld.world.CityStructures.Face;
import io.github.lukvi.verdenworld.world.CityStructures.Spec;
import io.github.lukvi.verdenworld.world.CityStructures.Theme;
import io.github.lukvi.verdenworld.world.CityStructures.Use;

/**
 * Traçado de cada vila, porto e lugar menor: ruas, praças, comércios e pontos reservados.
 * Dos livros vêm o caráter de cada lugar (Geerd nevada e a estalagem O Porco Dourado; Hyjnottir
 * murada e vigiada; Hejury agrícola; Okse porto florido; Verfaeg de palha e pedra escura; Rodi sobre
 * canais; Hjam entre dunas com caravanas; Villaes praiana). Medidas, nomes de estabelecimentos além
 * do Porco Dourado e a posição de cada coisa são adaptações de gameplay; Suttbahr, Juttok, Oerr e
 * Ost Sirener quase não são descritos.
 */
final class VillageLayouts {
    private VillageLayouts() { }

    /** Estabelecimento em lugar marcado; a fachada olha para {@code face}. */
    record Stamp(int x, int z, int w, int d, Face face, Use use, String sign) { }

    record Plaza(int x, int z, int radius, boolean well, int stalls) { }

    static final class Layout {
        final Spec spec;
        boolean walled;
        /** Ruas principais (com comércio na frente), ruas e becos; pontos relativos ao centro. */
        final List<double[][]> main = new ArrayList<>(), lanes = new ArrayList<>(), alleys = new ArrayList<>();
        final List<Stamp> stamps = new ArrayList<>();
        final List<Plaza> plazas = new ArrayList<>();
        /** Pontos usados por quadros, moradores e bancas do jogo: {x, z, raio}. */
        final List<int[]> keep = new ArrayList<>();
        Use[] frontage = {Use.TAVERN, Use.HOUSE, Use.SHOP, Use.HOUSE, Use.BAKERY, Use.HOUSE, Use.FORGE, Use.HOUSE};
        int floors = 2;

        Layout(String id, Theme theme, int radius) {
            this.spec = new Spec(id, theme, radius, 0);
        }

        private static double[][] line(int... p) {
            double[][] out = new double[p.length / 2][];
            for (int i = 0; i < out.length; i++) out[i] = new double[]{p[2 * i], p[2 * i + 1]};
            return out;
        }

        Layout main(int... p) { main.add(line(p)); return this; }
        Layout lane(int... p) { lanes.add(line(p)); return this; }
        Layout alley(int... p) { alleys.add(line(p)); return this; }
        Layout stamp(int x, int z, int w, int d, Face f, Use u, String sign) { stamps.add(new Stamp(x, z, w, d, f, u, sign)); return this; }
        Layout plaza(int x, int z, int radius, boolean well, int stalls) { plazas.add(new Plaza(x, z, radius, well, stalls)); return this; }
        Layout keep(int x, int z, int radius) { keep.add(new int[]{x, z, radius}); return this; }
        Layout frontage(Use... u) { frontage = u; return this; }
    }

    static final Map<String, Layout> ALL = new LinkedHashMap<>();

    private static Layout add(Layout l) {
        ALL.put(l.spec.id(), l);
        return l;
    }

    static {
        // Geerd: rua principal com a estalagem, ruas tortas e estreitas, praça do mercado.
        add(new Layout("geerd", Theme.FROST, 165))
                .main(-175, 6, -90, -4, -20, 2, 60, -6, 175, 4)
                .main(2, -175, -6, -90, 0, 0, 10, 80, -4, 175)
                .lane(-120, -100, -60, -55, 0, -48, 70, -62, 130, -100)
                .lane(-130, 90, -70, 55, 10, 62, 80, 48, 120, 90)
                .lane(-70, -55, -82, 0, -70, 55).lane(70, -62, 82, -4, 80, 48)
                .alley(-35, -50, -42, -2).alley(38, 2, 44, 58).alley(-110, 68, -112, -2)
                .plaza(0, 0, 17, true, 4)
                .stamp(-44, -30, 19, 15, Face.SOUTH, Use.INN, "Estalagem|O Porco|Dourado")
                .stamp(22, -26, 11, 10, Face.SOUTH, Use.SHOP, "Armas e|Lanças")
                .stamp(46, -26, 10, 9, Face.SOUTH, Use.FORGE, "Ferraria")
                .stamp(-40, 14, 13, 11, Face.NORTH, Use.TAVERN, "Taverna do|Viajante")
                .stamp(22, 14, 9, 9, Face.NORTH, Use.BAKERY, "Padaria")
                .stamp(20, -112, 13, 16, Face.WEST, Use.TEMPLE, "Casa dos|Monges")
                .stamp(-30, 108, 9, 9, Face.EAST, Use.APOTHECARY, "Ervas do|Xamã")
                .keep(27, -7, 3);

        // Hyjnottir: vila murada de pedra gasta, mercado pobre na praça, armazém e becos.
        Layout h = add(new Layout("hyjnottir", Theme.RUGGED, 150))
                .main(-165, 0, -80, 6, 0, 0, 70, -8, 165, 0)
                .main(0, 0, 8, 70, -4, 165)
                .lane(-110, -70, -40, -50, 30, -66, 105, -52)
                .lane(-105, 68, -50, 48, 30, 66, 100, 55)
                .lane(-60, -110, -48, -40, -58, 40, -46, 108)
                .lane(58, -105, 48, -30, 60, 40, 52, 105)
                .alley(-20, -55, -28, -2).alley(22, 4, 30, 62).alley(-105, -65, -108, 62).alley(100, -50, 104, 50)
                .plaza(0, 0, 18, false, 5)
                .stamp(72, 14, 17, 13, Face.NORTH, Use.SHOP, "Armazém de|Darius")
                .stamp(-92, -34, 9, 9, Face.SOUTH, Use.HOUSE, null)
                .stamp(20, 20, 11, 10, Face.NORTH, Use.TAVERN, "Taverna")
                .stamp(-38, 12, 9, 8, Face.NORTH, Use.BARRACKS, "Posto da|Guarda")
                .frontage(Use.HOUSE, Use.SHOP, Use.HOUSE, Use.HOUSE, Use.FORGE, Use.HOUSE)
                .keep(0, 0, 4);
        h.walled = true;

        // Hejury: povoado agrícola pequeno; os campos ficam em volta.
        add(new Layout("hejury", Theme.TIMBER, 130))
                .main(-145, -4, -60, 6, 0, 0, 70, 8, 145, -2)
                .lane(4, -95, -4, -40, 0, 0, 10, 50, 0, 95)
                .lane(-80, -48, -30, -40, 40, -52, 82, -44).lane(-78, 46, -20, 52, 46, 40, 80, 50)
                .plaza(0, 0, 13, true, 3)
                .stamp(-28, -26, 13, 11, Face.SOUTH, Use.TAVERN, "Taverna da|Colheita")
                .stamp(16, -24, 9, 9, Face.SOUTH, Use.BAKERY, "Padaria")
                .stamp(-28, 16, 10, 9, Face.NORTH, Use.FORGE, "Ferreiro")
                .stamp(18, 16, 9, 9, Face.NORTH, Use.SHOP, "Sementes")
                .frontage(Use.HOUSE, Use.HOUSE, Use.SHOP, Use.HOUSE)
                .keep(15, -10, 3);

        // Okse: porto movimentado; ruas floridas que descem até a praia ao norte.
        add(new Layout("okse", Theme.TIMBER, 195))
                .main(0, 200, -8, 100, 0, 0, 6, -60, 0, -122)
                .main(-190, 20, -100, 8, 0, 0, 100, 12, 190, 18)
                .main(-170, -105, -80, -96, 0, -104, 90, -94, 170, -102)
                .lane(-160, -50, -70, -44, 10, -52, 90, -46, 160, -54)
                .lane(-150, 70, -60, 62, 20, 74, 100, 64, 150, 72)
                .lane(-120, 130, -30, 122, 60, 134, 120, 124)
                .lane(-90, -102, -100, -40, -88, 40, -98, 128).lane(88, -100, 96, -30, 86, 50, 98, 126)
                .lane(-45, -100, -40, 0, -50, 70).lane(46, -96, 52, 0, 42, 70)
                .plaza(0, 0, 20, true, 6).plaza(0, -104, 14, false, 4)
                .stamp(-36, -92, 15, 12, Face.NORTH, Use.TAVERN, "Taverna da|Maré")
                .stamp(18, -92, 17, 13, Face.NORTH, Use.INN, "Estalagem|dos Navios")
                .stamp(-36, 24, 11, 10, Face.NORTH, Use.SHOP, "Flores e|Perfumes")
                .stamp(24, 26, 11, 10, Face.NORTH, Use.BAKERY, "Padaria")
                .stamp(-140, -92, 13, 11, Face.NORTH, Use.SHOP, "Redes e|Cordas")
                .stamp(120, -90, 13, 11, Face.NORTH, Use.SHOP, "Mercadorias|do Porto")
                .frontage(Use.SHOP, Use.HOUSE, Use.TAVERN, Use.HOUSE, Use.SHOP, Use.FORGE, Use.HOUSE, Use.BOOKSHOP,
                        Use.HOUSE, Use.APOTHECARY, Use.HOUSE, Use.INN)
                .keep(25, 16, 3);

        // Verfaeg: ruas de terra, casas de madeira e pedra escura com palha, saloon das caravanas.
        add(new Layout("verfaeg", Theme.STRAW, 120))
                .main(0, 135, -6, 60, 0, 0, 8, -60, 0, -130)
                .lane(-110, -10, -50, 6, 0, 0, 55, -10, 115, 4)
                .lane(-80, -62, -20, -55, 40, -68, 85, -58).lane(-85, 52, -30, 62, 35, 50, 80, 60)
                .alley(-42, -55, -46, 4).alley(40, -8, 44, 52)
                .plaza(0, 0, 14, true, 2)
                .stamp(14, -30, 17, 13, Face.WEST, Use.TAVERN, "Saloon")
                .stamp(-28, -28, 9, 9, Face.EAST, Use.SHOP, "Tapetes")
                .stamp(-28, 14, 10, 9, Face.EAST, Use.FORGE, "Ferrador")
                .frontage(Use.HOUSE, Use.HOUSE, Use.SHOP, Use.HOUSE);

        // Hjam: casas simples entre dunas, becos que levam ao centro e mercado de caravanas.
        add(new Layout("hjam", Theme.ADOBE, 130))
                .main(-145, 8, -60, -4, 0, 0, 65, 8, 145, -6)
                .main(0, -135, 6, -60, 0, 0, -8, 70, 0, 135)
                .alley(-85, -80, -40, -40, -12, -10).alley(85, -78, 42, -36, 12, -12)
                .alley(-88, 76, -44, 40, -12, 12).alley(84, 80, 40, 42, 12, 12)
                .lane(-90, -45, -85, 45).lane(88, -42, 84, 48).lane(-55, -82, 55, -86).lane(-52, 84, 56, 80)
                .plaza(0, 0, 17, true, 5)
                .stamp(-34, -32, 13, 11, Face.SOUTH, Use.TAVERN, "Taverna das|Dunas")
                .stamp(20, -30, 11, 10, Face.SOUTH, Use.SHOP, "Especiarias")
                .stamp(-34, 20, 11, 10, Face.NORTH, Use.INN, "Pouso das|Caravanas")
                .stamp(20, 22, 9, 9, Face.NORTH, Use.BAKERY, "Padaria")
                .frontage(Use.HOUSE, Use.SHOP, Use.HOUSE, Use.HOUSE)
                .keep(22, -12, 3);
        ALL.get("hjam").floors = 1;

        // Rodi: ruas entre canais, fachadas coloridas.
        add(new Layout("rodi", Theme.CANAL, 160))
                .main(-175, 0, 175, 0).main(0, -175, 0, 175)
                .lane(-160, -82, 160, -82).lane(-160, 82, 160, 82)
                .lane(-82, -160, -82, 160).lane(82, -160, 82, 160)
                .lane(-130, -125, 130, -125).lane(-130, 125, 130, 125)
                .alley(-124, -82, -124, 82).alley(124, -82, 124, 82)
                .plaza(0, 0, 15, false, 4)
                .stamp(8, -26, 13, 11, Face.WEST, Use.TAVERN, "Taverna do|Canal")
                .stamp(-22, -26, 11, 10, Face.EAST, Use.SHOP, "Lamparinas")
                .stamp(-22, 12, 9, 9, Face.EAST, Use.BAKERY, "Padaria")
                .frontage(Use.SHOP, Use.HOUSE, Use.HOUSE, Use.APOTHECARY, Use.HOUSE, Use.TAVERN, Use.HOUSE, Use.BOOKSHOP);

        // Villaes: povoado praiano pequeno; a praça aberta guarda as bancas do jogo.
        add(new Layout("villaes", Theme.TIMBER, 120))
                .main(95, 95, 40, 40, 0, 0, -45, 45, -86, 86)
                .lane(-110, -20, -50, -14, 0, 0, 50, -16, 108, -10)
                .lane(-30, -100, -20, -50, 0, 0).lane(-70, -62, 10, -70, 72, -58)
                .lane(20, 60, 90, 58)
                .plaza(0, 0, 11, false, 0)
                .stamp(50, 61, 17, 13, Face.NORTH, Use.TAVERN, "Taverna")
                .stamp(-32, -30, 9, 9, Face.SOUTH, Use.SHOP, "Pesca")
                .frontage(Use.HOUSE, Use.HOUSE, Use.HOUSE, Use.SHOP)
                .keep(-5, -5, 1).keep(5, -5, 1).keep(0, 5, 1).keep(58, 60, 3);
        ALL.get("villaes").floors = 1;

        // Maariz: a cidade murada dos piratas, de ruas tortas e tavernas (o mapa a desenha murada).
        Layout m = add(new Layout("maariz", Theme.TIMBER, 165))
                .main(-180, -8, -90, 2, 0, 0, 80, -10, 180, 4)
                .main(0, 0, -8, 60, 6, 120, 0, 180)
                .main(0, 0, 10, -70, -2, -150)
                .lane(-125, -75, -60, -62, -10, -80, 60, -66, 122, -80)
                .lane(-118, 72, -55, 55, 0, 70, 65, 56, 118, 74)
                .lane(-92, -112, -84, -40, -98, 30, -86, 112)
                .lane(90, -110, 80, -40, 96, 35, 84, 110)
                .alley(-45, -70, -52, -12).alley(42, 2, 50, 60).alley(-42, 6, -36, 58).alley(46, -64, 40, -12)
                .alley(-130, -35, -96, -34).alley(92, 40, 132, 46)
                .plaza(0, 0, 19, true, 6)
                .stamp(-44, -34, 19, 15, Face.SOUTH, Use.TAVERN, "Taverna do|Corsário")
                .stamp(24, -32, 13, 11, Face.SOUTH, Use.SHOP, "Mapas e|Bússolas")
                .stamp(-42, 16, 15, 12, Face.NORTH, Use.INN, "Estalagem|da Maré Alta")
                .stamp(24, 18, 13, 11, Face.NORTH, Use.TAVERN, "O Barril|Furado")
                .stamp(46, 20, 11, 10, Face.NORTH, Use.FORGE, "Ferreiro")
                .frontage(Use.TAVERN, Use.HOUSE, Use.SHOP, Use.HOUSE, Use.HOUSE, Use.INN, Use.HOUSE, Use.APOTHECARY)
                .keep(28, -10, 3);
        m.walled = true;

        // Montainezz: cidade dos monges e sábios; ruas de pedra tortas no vale, casas de neve no telhado.
        add(new Layout("montainezz", Theme.FROST, 215))
                .main(0, 196, -6, 110, 4, 50, 0, 0, -6, -45, 0, -90)
                .main(-220, 14, -130, 8, -60, 18, 0, 12, 70, 20, 140, 10, 220, 14)
                .main(-140, -84, -70, -76, 0, -84, 70, -74, 140, -84)
                .lane(-175, 112, -105, 98, -45, 112, 0, 104, 55, 116, 115, 100, 172, 112)
                .lane(-150, 62, -90, 52, -40, 66, 0, 58, 60, 68, 120, 54, 165, 66)
                .lane(-145, -40, -95, -32, -50, -46, 0, -36, 50, -48, 100, -34, 145, -42)
                .lane(-118, -80, -108, -20, -122, 50, -108, 120, -116, 165)
                .lane(112, -78, 122, -15, 106, 55, 120, 120, 110, 165)
                .lane(-58, -80, -68, -20, -52, 45, -66, 105, -56, 175)
                .lane(62, -76, 52, -18, 68, 48, 54, 110, 62, 175)
                .alley(-160, -20, -112, -12).alley(114, -62, 165, -52).alley(-52, 138, -10, 130).alley(10, 146, 56, 138)
                .alley(-92, 56, -90, 100).alley(86, 10, 90, 62).alley(-30, -78, -26, -40).alley(30, -40, 34, 10)
                .plaza(-9, 14, 25, true, 4)
                .stamp(14, 122, 17, 13, Face.WEST, Use.INN, "Pousada|da Neve")
                .stamp(-44, 30, 13, 11, Face.NORTH, Use.TAVERN, "Casa de Chá")
                .stamp(30, -12, 13, 11, Face.WEST, Use.TAVERN, "Taverna do|Peregrino")
                .stamp(-46, -26, 11, 10, Face.EAST, Use.BOOKSHOP, "Pergaminhos")
                .stamp(10, -66, 11, 10, Face.WEST, Use.APOTHECARY, "Ervas e|Flor de Lúnia")
                .stamp(-34, 76, 11, 9, Face.EAST, Use.SHOP, "Mantos|e Lãs")
                .stamp(12, 76, 9, 9, Face.WEST, Use.BAKERY, "Padaria")
                .stamp(-90, -2, 11, 9, Face.SOUTH, Use.FORGE, "Ferraria")
                .frontage(Use.HOUSE, Use.SHOP, Use.HOUSE, Use.HOUSE, Use.SHOP, Use.HOUSE)
                .keep(20, 15, 3);

        // Porto de Jord: cais de carga, quartel austero e ruas retas de serviço.
        add(new Layout("porto_jord", Theme.DARK, 150))
                .main(-165, 0, 165, 0).main(0, -165, 0, 165)
                .lane(-120, -62, 120, -62).lane(-120, 62, 120, 62)
                .lane(-70, -120, -70, 120).lane(70, -120, 70, 120)
                .plaza(0, 0, 16, true, 4)
                .stamp(-52, -38, 23, 15, Face.SOUTH, Use.BARRACKS, "Quartel do|Porto")
                .stamp(18, -30, 15, 12, Face.SOUTH, Use.TAVERN, "Taverna do|Cais")
                .stamp(18, 16, 15, 12, Face.NORTH, Use.INN, "Estalagem")
                .stamp(-40, 16, 13, 11, Face.NORTH, Use.FORGE, "Ferraria|Naval")
                .frontage(Use.SHOP, Use.HOUSE, Use.TAVERN, Use.HOUSE, Use.FORGE, Use.HOUSE)
                .keep(110, 0, 3);

        // Lugares quase sem descrição nos livros: vilas pequenas coerentes com a região.
        small("suttbahr", Theme.TIMBER, "Salão do|Clã");
        small("juttok", Theme.TIMBER, "Casa dos|Pescadores");
        small("oerr", Theme.FROST, "Lareira de|Oerr");
        small("ost_sirener", Theme.CANAL, "Taverna da|Sirene");
    }

    private static void small(String id, Theme theme, String tavern) {
        add(new Layout(id, theme, 95))
                .main(-105, 4, -40, -4, 0, 0, 45, 6, 105, -2)
                .lane(0, -85, 6, -40, 0, 0, -6, 45, 0, 85)
                .lane(-65, -42, 0, -36, 60, -46).lane(-60, 44, 0, 38, 62, 42)
                .plaza(0, 0, 10, true, 2)
                .stamp(12, -24, 15, 12, Face.WEST, Use.TAVERN, tavern)
                .stamp(-26, -22, 9, 9, Face.EAST, Use.SHOP, "Mercadorias")
                .stamp(-26, 12, 9, 9, Face.EAST, Use.FORGE, "Ferraria")
                .frontage(Use.HOUSE, Use.HOUSE, Use.SHOP, Use.HOUSE);
    }
}
