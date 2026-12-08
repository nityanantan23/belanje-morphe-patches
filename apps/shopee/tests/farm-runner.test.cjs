const vm=require('node:vm'),fs=require('node:fs'),assert=require('node:assert/strict');
const source=fs.readFileSync(require('node:path').join(__dirname,'../patches/src/main/resources/nity-farm-runner.js'),'utf8');
let checks=0;
function fixture(){
 const stage={visible:true,$children:[]};stage.stage=stage;
 function node(props={},parent=stage){const n={visible:true,alpha:1,stage,parent,$children:[],enabled:true,touchEnabled:true,width:100,height:40,localToGlobal:()=>({x:50,y:20}),...props};parent.$children.push(n);return n;}
 const main=node(),pop=node({name:'popLayer'});main.HarvestBtn=node({label:'Harvest Now',visible:false},main);main.PlantBtn=node({label:'Pick New Seed',visible:false},main);main.WaterNumber=node({text:'20'},main);
 const kettle=node({name:'kettle'}),water=node({KettleWaters:{},WaterNumber:{text:'4'}});
 let events=[];
 const c={location:{origin:'https://games.shopee.com.my',pathname:'/farm/'},document:{visibilityState:'visible'},egret_stages:[stage],egret:{TouchEvent:{TOUCH_TAP:'touchTap',dispatchTouchEvent:(n)=>{events.push(n);return true}}},options:{session:'test',farm:true},Date,console};c.window=c;
 function run(options={}){c.options={...c.options,...options};return JSON.parse(JSON.stringify(vm.runInNewContext(source.replace('__NITY_OPTIONS__','options'),c)));}
 return {c,node,main,pop,kettle,water,events,run};
}
function test(name,fn){fn();checks++;console.log('PASS',name);}
test('wrong origin cannot dispatch',()=>{let f=fixture();f.c.location.origin='https://other.example';assert.equal(f.run().status,'wrong_origin');assert.equal(f.events.length,0)});
test('hidden document cannot dispatch',()=>{let f=fixture();f.c.document.visibilityState='hidden';assert.equal(f.run().status,'not_visible');assert.equal(f.events.length,0)});
test('omitted capability cannot dispatch',()=>{let f=fixture();assert.equal(f.run({farm:false}).status,'disabled');assert.equal(f.events.length,0)});
test('unknown dialog blocks even a ready harvest',()=>{let f=fixture();f.main.HarvestBtn.visible=true;f.node({},f.pop);assert.equal(f.run().status,'unknown_dialog');assert.equal(f.events.length,0)});
test('harvest dispatches once across repeated evaluations',()=>{let f=fixture();f.main.HarvestBtn.visible=true;assert.equal(f.run().action,'harvest');assert.equal(f.run().status,'waiting_for_reward');assert.equal(f.events.length,1)});
test('hidden parent blocks its harvest',()=>{let f=fixture();f.main.visible=false;f.main.HarvestBtn.visible=true;assert.notEqual(f.run().action,'harvest')});
test('dry run plans without dispatch',()=>{let f=fixture();f.main.HarvestBtn.visible=true;assert.equal(f.run({dryRun:true}).status,'planned');assert.equal(f.events.length,0)});
test('reward confirmation ends before action',()=>{let f=fixture();f.node({text:'5 Coins'});f.node({text:'See My Coins'});assert.equal(f.run().status,'reward_confirmation');assert.equal(f.events.length,0)});
test('watering waits for confirmed state change',()=>{let f=fixture();assert.equal(f.run().action,'water');assert.equal(f.run().status,'waiting_for_water');assert.equal(f.events.length,1)});
test('watering cannot exceed three actions',()=>{let f=fixture();for(let i=0;i<3;i++){assert.equal(f.run().action,'water');f.water.WaterNumber.text=String(3-i);f.main.WaterNumber.text=String(19-i)}assert.equal(f.run().status,'watering_complete');assert.equal(f.events.length,3)});
test('empty water does not invoke a purchase prompt',()=>{let f=fixture();f.water.WaterNumber.text='0';assert.equal(f.run().status,'no_water');assert.equal(f.events.length,0)});
test('ambiguous harvest scene is rejected',()=>{let f=fixture();f.node({HarvestBtn:f.main.HarvestBtn,PlantBtn:f.main.PlantBtn});assert.equal(f.run().status,'unknown_scene');assert.equal(f.events.length,0)});
console.log(`${checks} state-transition and capability checks passed`);
