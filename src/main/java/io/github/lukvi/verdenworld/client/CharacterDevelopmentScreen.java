package io.github.lukvi.verdenworld.client;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.math.BigInteger;
import java.text.NumberFormat;
import java.util.Locale;
/** Ficha de desenvolvimento com moldura artesanal, cartões de atributos e progresso pixel-art. */
public final class CharacterDevelopmentScreen extends Screen {
 private static final int W=430,H=292;
 private static final int[] ACCENTS={0xFFE5B86C,0xFF9BC6D0,0xFFB7D58C,0xFFBCA0D8};
 private final NumberFormat fmt=NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"));
 private final NumberFormat decimalFmt=NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));
 private int left,top; private BigInteger xp=BigInteger.ZERO,level=BigInteger.ONE,points=BigInteger.ZERO;
 private final BigInteger[] values=new BigInteger[8];
 public CharacterDevelopmentScreen(String data){super(Text.literal("Desenvolvimento do personagem"));decimalFmt.setMaximumFractionDigits(1);for(int i=0;i<8;i++)values[i]=BigInteger.ZERO;updateData(data);}
 private String effectLabel(CharacterProgress.Attribute attribute,BigInteger value){
  return switch(attribute){
   case STRENGTH -> "Dano corpo a corpo: +"+percent(CharacterAttributePolicy.strengthDamageBonus(value));
   case DEXTERITY -> "Vel. de ataque: +"+percent(CharacterAttributePolicy.dexterityAttackSpeedBonus(value));
   case VITALITY -> "Vida máxima: +"+decimalFmt.format(CharacterAttributePolicy.vitalityHealthBonus(value))+" HP";
   case INTELLIGENCE -> "Magia +"+percent(CharacterAttributePolicy.intelligenceMagicDamageBonus(value))
           +" / Aura -"+percent(CharacterAttributePolicy.intelligenceMagicDamageBonus(value));
   case WISDOM -> "Aura: 1 a cada "+decimalFmt.format(CharacterAttributePolicy.auraRegenerationInterval(value)/20.0D)+" s";
   case SPIRIT -> "Aura máxima: "+fmt.format(100+CharacterAttributePolicy.spiritMaximumAuraBonus(value));
   case AGILITY -> "Movimento: +"+percent(CharacterAttributePolicy.agilityMovementSpeedBonus(value));
   case CHARISMA -> "Afinidade extra: +"+CharacterAttributePolicy.charismaAffinityBonus(value)+"/dia";
  };
 }
 private String percent(double value){return Math.round(value*100.0D)+"%";}
 public void updateData(String data){
  String[] f=(data==null?"":data).split(";",-1);
  try{xp=new BigInteger(f.length>0?f[0]:"0");}catch(Exception e){xp=BigInteger.ZERO;}
  try{level=new BigInteger(f.length>1?f[1]:"1");}catch(Exception e){level=BigInteger.ONE;}
  try{points=new BigInteger(f.length>2?f[2]:"0");}catch(Exception e){points=BigInteger.ZERO;}
  String[] s=f.length>3?f[3].split(","):new String[0];
  for(int i=0;i<8;i++)try{values[i]=new BigInteger(i<s.length?s[i]:"0");}catch(Exception e){values[i]=BigInteger.ZERO;}
 }
 @Override protected void init(){left=(width-W)/2;top=(height-H)/2;}
 @Override public void renderBackground(DrawContext c,int x,int y,float d){}
 private void card(DrawContext c,int x,int y,int w,int h,int accent){
  c.fill(x+2,y+2,x+w+2,y+h+2,0x88000000);c.fill(x,y,x+w,y+h,0xFF101813);
  c.fill(x+1,y+1,x+w-1,y+h-1,0xFF29382F);c.fill(x+2,y+2,x+w-2,y+3,accent);c.fill(x+2,y+2,x+4,y+h-2,0xFF80613B);
 }
 private void rune(DrawContext c,int x,int y){
  int g=0xFFE5BD78;c.fill(x+5,y,x+9,y+2,g);c.fill(x+2,y+2,x+12,y+5,g);c.fill(x,y+5,x+14,y+9,g);
  c.fill(x+3,y+9,x+11,y+12,g);c.fill(x+5,y+12,x+9,y+14,g);c.fill(x+5,y+4,x+9,y+9,0xFFFFE9B8);
 }
 @Override public void render(DrawContext c,int mx,int my,float delta){
  c.fill(0,0,width,height,0xC6000000);c.fill(left-7,top-7,left+W+7,top+H+7,0xD9000000);
  c.fill(left-5,top-5,left+W+5,top+H+5,0xFF0B120E);c.fill(left-3,top-3,left+W+3,top+H+3,0xFF9A7A4C);
  c.fill(left-1,top-1,left+W+1,top+H+1,0xFF17221C);c.fill(left,top,left+W,top+H,0xFF202A25);
  c.fill(left+2,top+2,left+W-2,top+31,0xFF30463B);c.fill(left+2,top+29,left+W-2,top+31,0xFF80613B);
  rune(c,left+12,top+8);c.drawTextWithShadow(textRenderer,Text.literal("CRÔNICA DO PERSONAGEM"),left+34,top+7,0xFFFFD88A);
  c.drawTextWithShadow(textRenderer,Text.literal("Atributos moldados pelas suas próprias escolhas"),left+34,top+19,0xFFD5D2C4);
  c.drawTextWithShadow(textRenderer,Text.literal("NÍVEL "+fmt.format(level)),left+20,top+42,0xFFFFE5B0);
  c.drawTextWithShadow(textRenderer,Text.literal("EXPERIÊNCIA  "+fmt.format(xp)+" XP"),left+130,top+42,0xFFE1D8C7);
  card(c,left+315,top+36,96,28,0xFFE5BD78);
  c.drawCenteredTextWithShadow(textRenderer,Text.literal(fmt.format(points)+" PONTOS"),left+363,top+46,0xFFFFE6B5);
  double p=0;try{BigInteger floor=level.subtract(BigInteger.ONE).pow(2).multiply(BigInteger.valueOf(100));
   BigInteger next=level.pow(2).multiply(BigInteger.valueOf(100));
   p=new java.math.BigDecimal(xp.subtract(floor).max(BigInteger.ZERO)).divide(new java.math.BigDecimal(next.subtract(floor).max(BigInteger.ONE)),6,java.math.RoundingMode.DOWN).doubleValue();
  }catch(Exception ignored){}
  c.fill(left+20,top+68,left+410,top+76,0xFF101713);int fill=(int)(388*Math.max(0,Math.min(1,p)));
  c.fill(left+21,top+69,left+21+fill,top+75,0xFFE0B46C);c.fill(left+21,top+69,left+21+fill,top+70,0xFFFFE5B0);
  c.drawTextWithShadow(textRenderer,Text.literal("ATRIBUTOS"),left+20,top+84,0xFFFFD88A);
  c.drawTextWithShadow(textRenderer,Text.literal("Cada nível concede 1 ponto para distribuir livremente."),left+104,top+84,0xFFBFB9A8);
  CharacterProgress.Attribute[] a=CharacterProgress.Attribute.values();
  for(int i=0;i<a.length;i++){
   int col=i%2,row=i/2,x=left+18+col*198,y=top+101+row*36;card(c,x,y,190,32,ACCENTS[row]);
   c.drawTextWithShadow(textRenderer,Text.literal(a[i].abbreviation()),x+9,y+6,ACCENTS[row]);
   c.drawTextWithShadow(textRenderer,Text.literal(textRenderer.trimToWidth(
           a[i].displayName()+" · "+fmt.format(values[i]),110)),x+43,y+5,0xFFF1E8D6);
   c.drawTextWithShadow(textRenderer,Text.literal(textRenderer.trimToWidth(
           effectLabel(a[i],values[i]),110)),x+43,y+17,0xFFBFB9A8);
   boolean enabled=points.signum()>0;int bx=x+159,by=y+7;
   c.fill(bx,by,bx+23,by+20,enabled?0xFF536A52:0xFF3A443C);
   c.fill(bx,by,bx+23,by+1,enabled?0xFFD9B66F:0xFF596057);
   c.drawCenteredTextWithShadow(textRenderer,Text.literal("+"),bx+11,by+6,enabled?0xFFFFE7B7:0xFF8C9289);
  }
  c.drawTextWithShadow(textRenderer,Text.literal("Redistribuição: use um Selo de Reorientação."),left+20,top+251,0xFFD9C9A9);
  c.drawTextWithShadow(textRenderer,Text.literal("A morte não remove XP, níveis ou atributos."),left+20,top+264,0xFF9EAA9D);
  c.fill(left+W-93,top+H-25,left+W-17,top+H-7,0xFF5A4935);
  c.drawCenteredTextWithShadow(textRenderer,Text.literal("VOLTAR"),left+W-55,top+H-20,0xFFFFE6B5);
  super.render(c,mx,my,delta);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){
  if(button!=0)return super.mouseClicked(mx,my,button);int x=(int)mx-left,y=(int)my-top;
  if(x>=W-96&&x<=W-14&&y>=H-28&&y<=H-4){close();return true;}
  CharacterProgress.Attribute[] a=CharacterProgress.Attribute.values();
  for(int i=0;i<a.length;i++){int col=i%2,row=i/2,cx=18+col*198,cy=101+row*36;
   if(x>=cx+155&&x<=cx+185&&y>=cy+4&&y<=cy+28&&points.signum()>0){
    ClientPlayNetworking.send(new VerdenCharacterProgressActionPayload("allocate",a[i].name()));return true;
   }}
  return super.mouseClicked(mx,my,button);
 }
 @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==GLFW.GLFW_KEY_ESCAPE){close();return true;}return super.keyPressed(key,scan,modifiers);}
 @Override public boolean shouldPause(){return false;}
}