const $=id=>document.getElementById(id);
async function api(path,method='GET',body) {
  const response=await fetch(path,{method,headers:{'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});
  if (!response.ok) {const error=await response.json();throw new Error(error.detail+(error.errors?' '+Object.entries(error.errors).map(([k,v])=>`${k}: ${v}`).join('; '):''));}
  return response.status===204?null:response.json();
}
let busy=false;
async function run(work) {if(busy)return;busy=true;document.querySelectorAll('button').forEach(b=>b.disabled=true);try{await work();}catch(e){$('message').textContent=e.message;$('message').className='error';}finally{busy=false;document.querySelectorAll('button').forEach(b=>b.disabled=false);}}
function node(tag,value){const n=document.createElement(tag);n.textContent=value;return n;}
function reset(){$('form').reset();$('id').value='';$('heading').textContent='Create customer';}
async function load(){
  const customers=await api('/api/customers?'+new URLSearchParams({name:$('name').value}));
  const stats=await api('/api/customers/statistics');
  $('count').textContent=`Total customers: ${stats.totalCustomers}. Matching: ${customers.length}.`;
  $('customers').replaceChildren();
  for(const customer of customers){
    const row=node('tr','');row.append(node('td',customer.id),node('td',`${customer.firstName} ${customer.lastName}`),node('td',customer.email));
    const actions=node('td',''),edit=node('button','Edit'),del=node('button','Delete');edit.className='secondary';del.className='danger';
    edit.onclick=()=>{for(const key of ['id','firstName','lastName','email'])$(key).value=customer[key];$('heading').textContent='Edit customer';$('firstName').focus();};
    del.onclick=()=>{if(confirm(`Delete ${customer.firstName} ${customer.lastName}?`))run(async()=>{await api(`/api/customers/${customer.id}`,'DELETE');if($('id').value===String(customer.id))reset();await load();$('message').className='';$('message').textContent='Customer deleted.';});};
    actions.append(edit,del);row.append(actions);$('customers').append(row);
  }
}
$('form').onsubmit=e=>{e.preventDefault();run(async()=>{const id=$('id').value;await api('/api/customers'+(id?`/${id}`:''),id?'PUT':'POST',Object.fromEntries(['firstName','lastName','email'].map(k=>[k,$(k).value.trim()])));reset();await load();$('message').className='';$('message').textContent=id?'Customer updated.':'Customer created.';});};
$('cancel').onclick=reset;$('filter').onsubmit=e=>{e.preventDefault();run(load);};run(load);
