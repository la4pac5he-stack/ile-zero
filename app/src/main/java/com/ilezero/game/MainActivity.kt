package com.ilezero.game

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Jungle=Color(0xFF102F2A)
private val Panel=Color(0xFF19483E)
private val Sand=Color(0xFFF4E8C9)
private val Gold=Color(0xFFFFC857)
private val Leaf=Color(0xFF32845F)

data class GameState(
 val day:Int=1,val health:Int=100,val hunger:Int=85,val thirst:Int=85,val energy:Int=90,
 val wood:Int=0,val stone:Int=0,val food:Int=0,val water:Int=0,val bandages:Int=0,
 val x:Int=4,val y:Int=4,val island:Int=1,val actions:Int=0,
 val shelter:Boolean=false,val fire:Boolean=false,val spear:Boolean=false,val farm:Boolean=false,val raft:Boolean=false,
 val animal:Boolean=false,val animalHp:Int=0,val animalName:String="Sanglier",val animalX:Int=-1,val animalY:Int=-1,
 val kills:Int=0,val message:String="Tu as échoué sur une île inconnue. Trouve de l'eau et de la nourriture.",
 val ended:Boolean=false,val victory:Boolean=false
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{IleZero(this)}}}

private fun load(ctx:Context):GameState{
 val p=ctx.getSharedPreferences("ile_zero_save",Context.MODE_PRIVATE)
 if(!p.getBoolean("saved",false))return GameState()
 return GameState(day=p.getInt("day",1),health=p.getInt("health",100),hunger=p.getInt("hunger",85),thirst=p.getInt("thirst",85),
 energy=p.getInt("energy",90),wood=p.getInt("wood",0),stone=p.getInt("stone",0),food=p.getInt("food",0),water=p.getInt("water",0),
 bandages=p.getInt("bandages",0),x=p.getInt("x",4),y=p.getInt("y",4),island=p.getInt("island",1),actions=p.getInt("actions",0),
 shelter=p.getBoolean("shelter",false),fire=p.getBoolean("fire",false),spear=p.getBoolean("spear",false),farm=p.getBoolean("farm",false),
 raft=p.getBoolean("raft",false),animal=p.getBoolean("animal",false),animalHp=p.getInt("animalHp",0),
 animalName=p.getString("animalName","Sanglier")?:"Sanglier",animalX=p.getInt("animalX",-1),animalY=p.getInt("animalY",-1),
 kills=p.getInt("kills",0),message=p.getString("message","Partie restaurée.")?:"Partie restaurée.",
 ended=p.getBoolean("ended",false),victory=p.getBoolean("victory",false))
}
private fun save(ctx:Context,s:GameState){
 val e=ctx.getSharedPreferences("ile_zero_save",Context.MODE_PRIVATE).edit()
 e.putBoolean("saved",true).putInt("day",s.day).putInt("health",s.health).putInt("hunger",s.hunger).putInt("thirst",s.thirst).putInt("energy",s.energy)
 .putInt("wood",s.wood).putInt("stone",s.stone).putInt("food",s.food).putInt("water",s.water).putInt("bandages",s.bandages)
 .putInt("x",s.x).putInt("y",s.y).putInt("island",s.island).putInt("actions",s.actions)
 .putBoolean("shelter",s.shelter).putBoolean("fire",s.fire).putBoolean("spear",s.spear).putBoolean("farm",s.farm).putBoolean("raft",s.raft)
 .putBoolean("animal",s.animal).putInt("animalHp",s.animalHp).putString("animalName",s.animalName).putInt("animalX",s.animalX).putInt("animalY",s.animalY)
 .putInt("kills",s.kills).putString("message",s.message).putBoolean("ended",s.ended).putBoolean("victory",s.victory).apply()
}
private fun terrain(x:Int,y:Int,island:Int):String{
 if(x==4&&y==4)return "🏖️"
 val n=Math.floorMod(x*31+y*17+x*y*7+island*19,11)
 return when(n){0,1->"🌴";2,3->"🌳";4->"🪨";5,6->"🍓";7->"💧";8->"🌿";else->"🌲"}
}

@Composable private fun IleZero(ctx:Context){
 var g by remember{mutableStateOf(load(ctx))}
 LaunchedEffect(g){save(ctx,g)}
 fun turn(input:GameState,info:String){
  var s=input.copy(health=input.health.coerceIn(0,100),hunger=input.hunger.coerceIn(0,100),thirst=input.thirst.coerceIn(0,100),
   energy=input.energy.coerceIn(0,100),wood=input.wood.coerceIn(0,99),stone=input.stone.coerceIn(0,99),food=input.food.coerceIn(0,99),
   water=input.water.coerceIn(0,99),bandages=input.bandages.coerceIn(0,5),x=input.x.coerceIn(0,8),y=input.y.coerceIn(0,8),
   island=input.island.coerceIn(1,3),actions=input.actions+1)
  var msg=info
  if(s.actions>=8){
   s=s.copy(actions=0,day=s.day+1,hunger=(s.hunger-8).coerceAtLeast(0),thirst=(s.thirst-9).coerceAtLeast(0),
    energy=(s.energy+if(s.shelter)16 else 7).coerceAtMost(100))
   when(s.day%4){0->{if(!s.shelter)s=s.copy(health=s.health-8);if(s.fire)s=s.copy(fire=false);msg+=" Orage violent."}
    1->{s=s.copy(thirst=s.thirst-6);msg+=" Soleil brûlant."};2->{s=s.copy(water=s.water+1);msg+=" La pluie remplit une gourde."};else->msg+=" Vent fort."}
   if(s.farm)s=s.copy(food=s.food+2)
   if(s.fire)s=s.copy(health=s.health+2)
  }
  if(s.hunger<=0||s.thirst<=0)s=s.copy(health=s.health-(if(s.hunger<=0)12 else 0)-(if(s.thirst<=0)18 else 0))
  if(s.health<=0)s=s.copy(ended=true,victory=false)
  g=s.copy(message=if(s.wood>=99||s.stone>=99||s.food>=99||s.water>=99)msg+" Stockage maximum atteint." else msg)
 }
 fun move(dx:Int,dy:Int){
  if(g.ended||g.energy<5)return
  val nx=(g.x+dx).coerceIn(0,8);val ny=(g.y+dy).coerceIn(0,8);if(nx==g.x&&ny==g.y)return
  var s=g.copy(x=nx,y=ny,energy=g.energy-5,hunger=g.hunger-2,thirst=g.thirst-3);var msg="Tu explores un nouveau secteur."
  if(g.animal){val ax=g.animalX+(nx-g.animalX).compareTo(0);val ay=g.animalY+(ny-g.animalY).compareTo(0)
   s=s.copy(animalX=ax.coerceIn(0,8),animalY=ay.coerceIn(0,8));if(ax==nx&&ay==ny){s=s.copy(health=s.health-5);msg+=" Le prédateur te blesse."}
  }else if(Math.floorMod(nx*7+ny*11+g.day*3+g.island*5,9)==0){
   val name=if((nx+ny)%2==0)"Sanglier" else "Chacal"
   s=s.copy(animal=true,animalName=name,animalHp=if(name=="Sanglier")60 else 45,animalX=if(nx<8)nx+1 else nx-1,animalY=ny);msg+=" Un animal apparaît !"
  }
  turn(s,msg)
 }
 fun act(kind:String){
  if(g.ended)return
  var s=g;var msg=""
  when(kind){
   "collect"->{if(g.energy<4)return;s=s.copy(energy=s.energy-4);when(terrain(g.x,g.y,g.island)){
    "🌴","🌳","🌲"->{s=s.copy(wood=s.wood+2);msg="Tu récoltes 2 bois."};"🪨"->{s=s.copy(stone=s.stone+2);msg="Tu récupères 2 pierres."}
    "🍓"->{s=s.copy(food=s.food+2);msg="Tu cueilles 2 fruits."};"💧"->{s=s.copy(water=s.water+2);msg="Tu remplis 2 gourdes."}
    else->{s=s.copy(wood=s.wood+1,food=s.food+1);msg="Tu trouves du bois et des baies."}}}
   "eat"->{if(s.food<1)return;s=s.copy(food=s.food-1,hunger=s.hunger+32);msg="Tu manges."}
   "drink"->{if(s.water<1)return;s=s.copy(water=s.water-1,thirst=s.thirst+38);msg="Tu bois."}
   "rest"->{s=s.copy(energy=s.energy+30,hunger=s.hunger-3,thirst=s.thirst-3);msg="Tu te reposes."}
   "craft"->{if(s.food<2||s.wood<1||s.bandages>=5)return;s=s.copy(food=s.food-2,wood=s.wood-1,bandages=s.bandages+1);msg="Bandage fabriqué."}
   "heal"->{if(s.bandages<1||s.health>=100)return;s=s.copy(bandages=s.bandages-1,health=s.health+30);msg="Bandage utilisé : +30 santé."}
   "shelter"->{if(s.wood<6||s.shelter)return;s=s.copy(wood=s.wood-6,shelter=true);msg="Abri construit."}
   "fire"->{if(s.wood<3||s.stone<2||s.fire)return;s=s.copy(wood=s.wood-3,stone=s.stone-2,fire=true);msg="Feu allumé."}
   "spear"->{if(s.wood<3||s.stone<2||s.spear)return;s=s.copy(wood=s.wood-3,stone=s.stone-2,spear=true);msg="Lance fabriquée."}
   "farm"->{if(s.wood<5||s.food<2||s.farm)return;s=s.copy(wood=s.wood-5,food=s.food-2,farm=true);msg="Potager construit."}
   "harvest"->{if(!s.farm)return;s=s.copy(food=s.food+3);msg="Tu récoltes 3 fruits."}
   "raft"->{if(s.wood<12||s.stone<3||!s.shelter||s.raft)return;s=s.copy(wood=s.wood-12,stone=s.stone-3,raft=true);msg="Radeau construit."}
   "travel"->{if(!s.raft)return;if(s.island==3){s=s.copy(ended=true,victory=true);msg="Route de secours découverte : victoire !"}
    else{s=s.copy(island=s.island+1,x=4,y=4,animal=false,animalHp=0,animalX=-1,animalY=-1,energy=s.energy-12);msg="Tu découvres une nouvelle île."}}
   "fight"->{if(!s.animal||kotlin.math.abs(s.animalX-s.x)+kotlin.math.abs(s.animalY-s.y)>1||s.energy<5)return
    val left=s.animalHp-(if(s.spear)40 else 15);if(left<=0){s=s.copy(animal=false,animalHp=0,animalX=-1,animalY=-1,kills=s.kills+1,food=s.food+2,energy=s.energy-5);msg="Animal repoussé : +2 fruits."}
    else{s=s.copy(animalHp=left,health=s.health-12,energy=s.energy-7);msg="L'animal riposte. PV restants : "+left}}
   "flee"->{if(!s.animal||s.energy<4)return;val dx=(s.animalX-s.x).compareTo(0);val dy=(s.animalY-s.y).compareTo(0)
    s=s.copy(animalX=(s.animalX+if(dx==0)1 else dx).coerceIn(0,8),animalY=(s.animalY+if(dy==0)1 else dy).coerceIn(0,8),energy=s.energy-4);msg="Tu esquives."}
  }
  if(msg.isNotEmpty())turn(s,msg)
 }
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF91D5A9),background=Jungle,surface=Panel,onBackground=Sand,onSurface=Sand)){
  Column(Modifier.fillMaxSize().background(Jungle).verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("ÎLE ZÉRO",fontSize=28.sp,fontWeight=FontWeight.Black,color=Sand);Text("SURVIE • EXPLORATION",fontSize=10.sp,color=Sand)}
    Text("ÎLE "+g.island+" • JOUR "+g.day,color=Gold,fontWeight=FontWeight.Bold)}
   Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF124E58))){Column(Modifier.fillMaxWidth().padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally){
    Text(when(g.island){1->"🌅 ÎLE DU NAUFRAGE";2->"🌲 ÎLE DES BRUMES";else->"🪨 ÎLE DES CENDRES"},color=Gold,fontWeight=FontWeight.Bold)
    for(y in 0..8)Row(horizontalArrangement=Arrangement.Center){for(x in 0..8){
     val player=x==g.x&&y==g.y;val beast=g.animal&&x==g.animalX&&y==g.animalY;val visible=kotlin.math.abs(x-g.x)<=2&&kotlin.math.abs(y-g.y)<=2
     val symbol=when{player->"🧑";beast->if(g.animalName=="Chacal")"🐺" else "🐗";!visible->"❔";x==4&&y==4&&g.shelter->"🏕️";x==4&&y==4&&g.fire->"🔥";else->terrain(x,y,g.island)}
     Box(Modifier.padding(2.dp).size(32.dp).background(if(player)Gold else if(!visible)Color(0xFF102E3A) else Color(0xFF286747),RoundedCornerShape(6.dp)).clickable(enabled=visible&&!player&&kotlin.math.abs(x-g.x)+kotlin.math.abs(y-g.y)==1&&!g.ended){move(x-g.x,y-g.y)},contentAlignment=Alignment.Center){Text(symbol,fontSize=15.sp)}
    }}
    Text("Touche une case voisine pour explorer",fontSize=11.sp,color=Sand)
   }}
   Card(colors=CardDefaults.cardColors(containerColor=Panel)){Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Stat("❤️ Santé",g.health);Stat("🍖 Faim",g.hunger);Stat("💧 Soif",g.thirst);Stat("⚡ Énergie",g.energy)}}
   Text("SAC • Bois "+g.wood+" • Pierre "+g.stone+" • Fruits "+g.food+" • Eau "+g.water+" • Bandages "+g.bandages,color=Gold,fontWeight=FontWeight.Bold)
   Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){GameButton("Récolter",Modifier.weight(1f),enabled=g.energy>=4){act("collect")};GameButton("Manger",Modifier.weight(1f),enabled=g.food>0&&g.hunger<100){act("eat")};GameButton("Boire",Modifier.weight(1f),enabled=g.water>0&&g.thirst<100){act("drink")};GameButton("Repos",Modifier.weight(1f),enabled=g.energy<100){act("rest")}}
   Text("SOINS & FABRICATION",color=Gold,fontWeight=FontWeight.Bold)
   GameButton("Fabriquer bandage • 2 fruits + 1 bois",enabled=g.food>=2&&g.wood>=1&&g.bandages<5){act("craft")};GameButton("Utiliser bandage • +30 santé",enabled=g.bandages>0&&g.health<100){act("heal")}
   GameButton("Construire abri • 6 bois",enabled=g.wood>=6&&!g.shelter){act("shelter")};GameButton("Feu • 3 bois + 2 pierres",enabled=g.wood>=3&&g.stone>=2&&!g.fire){act("fire")};GameButton("Lance • 3 bois + 2 pierres",enabled=g.wood>=3&&g.stone>=2&&!g.spear){act("spear")}
   GameButton("Potager • 5 bois + 2 fruits",enabled=g.wood>=5&&g.food>=2&&!g.farm){act("farm")};GameButton("Récolter potager • +3 fruits",enabled=g.farm&&g.food<=96){act("harvest")}
   GameButton("Radeau • 12 bois + 3 pierres + abri",enabled=g.wood>=12&&g.stone>=3&&g.shelter&&!g.raft){act("raft")}
   if(g.raft&&!g.ended)GameButton(if(g.island<3)"Naviguer vers l'île suivante" else "Atteindre la zone de secours",enabled=g.raft&&g.energy>=12){act("travel")}
   if(g.animal){Text(g.animalName+" • "+g.animalHp+" PV • Animaux repoussés : "+g.kills,color=Gold);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){GameButton("Attaquer",Modifier.weight(1f),enabled=kotlin.math.abs(g.animalX-g.x)+kotlin.math.abs(g.animalY-g.y)<=1&&g.energy>=5){act("fight")};GameButton("Esquiver",Modifier.weight(1f),enabled=g.energy>=4){act("flee")}}}
   Text("JOURNAL",color=Gold,fontWeight=FontWeight.Bold);Text(g.message,color=Sand,fontSize=13.sp)
   if(g.ended){Text(if(g.victory)"🏆 VICTOIRE !" else "☠️ FIN DE PARTIE",color=Gold,fontWeight=FontWeight.Black);GameButton("Nouvelle partie"){g=GameState()}}
   else GameButton("Recommencer"){g=GameState()}
   Text("Version 1.7.0 • Sauvegarde automatique",fontSize=10.sp,color=Sand)
  }
 }
}
@Composable private fun Stat(label:String,value:Int){Column{Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,color=Sand);Text(value.toString()+"%",color=Sand)}
 LinearProgressIndicator(progress={value.coerceIn(0,100)/100f},modifier=Modifier.fillMaxWidth().height(7.dp),color=if(value>50)Color(0xFF80D6A5)else Color(0xFFFFB45C),trackColor=Color(0xFF315F55))}}
@Composable private fun GameButton(label:String,modifier:Modifier=Modifier,enabled:Boolean=true,onClick:()->Unit){Button(onClick=onClick,enabled=enabled,modifier=modifier.fillMaxWidth().heightIn(min=44.dp),colors=ButtonDefaults.buttonColors(containerColor=Leaf,disabledContainerColor=Color(0xFF344A43),disabledContentColor=Color(0xFF9BAAA3)),shape=RoundedCornerShape(10.dp),contentPadding=PaddingValues(7.dp)){Text(label,fontSize=12.sp,fontWeight=FontWeight.SemiBold)}}
