const fs=require('fs'),vm=require('vm'),assert=require('node:assert/strict');
const isValidElement=x=>!!x&&typeof x==='object'&&x.$$element===true;
const R={
  createElement:(type,props,...children)=>({$$element:true,type,key:props&&props.key,props:{...props,children:children.length===1?children[0]:children}}),
  isValidElement,cloneElement:(node,props,...children)=>({...node,props:{...node.props,...props,children:children.length===1?children[0]:children}}),
  Children:{toArray:x=>(Array.isArray(x)?x:[x]).flat(Infinity).filter(x=>x!==null&&x!==undefined&&x!==false)},
  useSyncExternalStore:(sub,get)=>get(),useState:x=>[x,()=>{}],useEffect:()=>{}
};
const N={View:'View',Text:'Text',Pressable:'Pressable',Switch:'Switch',Image:'Image',Modal:'Modal',FlatList:'FlatList',ScrollView:'ScrollView',
  Share:{share:async()=>({nityState:JSON.stringify({premiumFlags:true})})},AppState:{addEventListener:()=>({remove(){}})},
  Platform:{OS:'android'},StatusBar:{currentHeight:24},Alert:{alert(){}}};
const context={Set,JSON,Object,globalThis:null};context.globalThis=context;
context.__r=id=>id===70?R:id===1?N:id===1691?{useColors:()=>({text:'#111',bg:'#fff',card:'#fff',muted:'#737373',border:'#eee'})}:assert.fail('Unexpected module '+id);
const api=vm.runInNewContext(fs.readFileSync(__dirname+'/../ui/nity-mods.js','utf8'),context);
const h=R.createElement;
function count(node,predicate){if(!isValidElement(node))return 0;return (predicate(node)?1:0)+R.Children.toArray(node.props.children).reduce((n,c)=>n+count(c,predicate),0);}
let more=h('Screen',{},h('Header',{},'More'),h('Card',{},'Ask Belanje'),h('Text',{},'EVERYDAY'),h('Grid',{},'Accounts'));
let result=api.more(more);
assert.equal(count(result,n=>n.type===api._test.MoreSection),1);
assert.equal(result.props.children[2].type,api._test.MoreSection);
let shareHandler=()=>42;
let reminder=h('Modal',{},h('Stack',{},h('TextInput',{value:'Existing message'}),h('Button',{title:'Share reminder',loading:false,onPress:shareHandler})));
result=api.reminder(reminder);assert.equal(count(result,n=>n.type===api._test.InlineQr),1);
assert.equal(count(result,n=>n.props.onPress===shareHandler),1);
let billHandler=()=>99;
let bills=h('BottomSheet',{},h('Text',{},'Bill Splits'),h('BottomSheetScrollView',{contentContainerStyle:{},showsVerticalScrollIndicator:false},h('Button',{title:'Share via WhatsApp',onPress:billHandler})));
result=api.bill(bills);assert.equal(count(result,n=>n.type===api._test.InlineQr),1);
assert.equal(count(result,n=>n.props.onPress===billHandler),1);
let purchase=()=>{},plan={isPremium:false,plan:'free',expiresAt:null,presentPaywall:purchase,canAccess:()=>false,enforcePlanGates:true};
let changed=api.premium(plan);assert.equal(changed.isPremium,true);assert.equal(changed.canAccess('example'),true);
assert.equal(changed.plan,'both');assert.equal(plan.plan,'free');assert.equal(changed.isPersonal,true);assert.equal(changed.isBusiness,true);assert.equal(changed.isBoth,true);assert.equal(changed.expiresAt,null);assert.equal(changed.presentPaywall,purchase);assert.equal(plan.isPremium,false);
for(const key of ['accounts','savingsGoals','loans','subscriptions','smartAutomation','receiptOcr','bankStatementImport','invoicesPerMonth','inventoryItems']){
  let capped={blocked:true,limit:3,currentCount:999,limitLabel:key,message:'Upgrade',presentPaywall:purchase};
  let unlimited=api.limit(capped);
  assert.equal(unlimited.blocked,false);assert.equal(unlimited.limit,null);assert.equal(unlimited.message,null);
  assert.equal(unlimited.currentCount,999);assert.equal(unlimited.presentPaywall,purchase);assert.equal(capped.blocked,true);
}
api._test.notify({premiumFlags:false});
let originalLimit={blocked:true,limit:3};assert.equal(api.limit(originalLimit),originalLimit);
assert.equal(api.premium(plan),plan);
assert.equal(api.more(null),null);assert.equal(api.reminder(null),null);assert.equal(api.bill(null),null);
console.log('PASS: More section placement, reminder controls, unchanged WhatsApp handler, local flags toggle, purchase data preserved, empty render handling.');
