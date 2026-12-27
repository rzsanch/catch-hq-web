/* The Catch HQ onboarding questions (Rick, Dec 17 2026; shared Dec 27 2026).
   Used by Admin › Onboarding in HQ and by the customer's private link page (/onboard/).
   Never ask for passwords, API keys, or card or bank numbers here. */
/* Modules (Rick, Dec 27 2026): Basics are included for every Toast restaurant; Add-ons are chosen by the owner.
   Pricing is decided later, so the page shows no prices. Each section below with `m` only shows when one of those
   modules is picked. */
window.OB_MODS=[
  {k:'glance',t:'Daily Glance',d:'Yesterday at a glance, plus week, month and year sales, guests and food/bar split',core:true},
  {k:'labor',t:'Labor',d:'True labor % with payroll taxes, labor by day, hour and job, early clock-ins',core:true},
  {k:'audit',t:'Morning Audit',d:'Daily cash & tip audit email: deposits, discounts, gift cards',core:true},
  {k:'alerts',t:'Alerts',d:'Same-day voids, comps, overtime and open-check alerts',core:true},
  {k:'team',t:'Team access',d:'Owner, GM and staff roles on the web and the iPhone app',core:true},
  {k:'invoices',t:'Invoices & Costs',d:'Invoice email drop and vendor portal pulls, read into HQ: price-change alerts, vendor spend by month'},
  {k:'products',t:'Products',d:'Bar & food inventory counts, pars, drink & food recipes, plate costs, menu prices, food & bar cost % and bar usage'},
  {k:'sched',t:'Scheduling',d:'Build schedules, team schedule app, time off, availability, shift trades, schedule texts & emails'},
  {k:'tips',t:'Tips',d:'Server tip-out audit and back-of-house tip pool'},
  {k:'staff',t:'Staff Hub',d:'Team messages, handbook signing, staff ID card'},
  {k:'events',t:'Events & Bookings',d:'Events calendar, online booking and reservation pages, guest confirmations and reminders, booking numbers'},
  {k:'screens',t:'Screens & Sound',d:'TV screen slides and playlists, menu boards, music and sound zones'},
  {k:'marketing',t:'Marketing',d:'Social posts, stories and email campaigns, done for you'}];
window.OB_DAYS=['Mon','Tue','Wed','Thu','Fri','Sat','Sun'];
window.OB_Q=[
    {k:'plan',t:'Choose what you need',f:[
      {k:'mods',l:'Pick the parts of HQ you want to use',t:'mods',req:true}]},
    {k:'biz',t:'Business & owners',f:[
      {k:'legal',l:'Legal business name',req:1,ph:'e.g. Fishermen\'s Catch LLC'},
      {k:'dba',l:'Restaurant name (what guests see)',req:1},
      {k:'concept',l:'Concept / cuisine',ph:'e.g. Waterfront seafood, full bar'},
      {k:'opened',l:'Year opened',t:'number'},
      {k:'street',l:'Street address',req:1},{k:'city',l:'City',req:1},{k:'state',l:'State',req:1},{k:'zip',l:'ZIP',req:1},
      {k:'tz',l:'Time zone',t:'select',req:1,o:['America/Los_Angeles','America/Denver','America/Phoenix','America/Chicago','America/New_York','Pacific/Honolulu','America/Anchorage']},
      {k:'phone',l:'Main phone',t:'tel',req:1},{k:'email',l:'Main email',t:'email',req:1},{k:'web',l:'Website',t:'url'},
      {k:'size',l:'Number of employees',t:'select',o:['1–10','11–25','26–50','51–100','100+']},
      {k:'owners',l:'Owners',t:'rows',req:1,c:[['name','Name'],['email','Email','email'],['mobile','Mobile','tel'],['title','Title']]},
      {k:'contact',l:'Main contact for setup (if not an owner)',t:'rows',c:[['name','Name'],['email','Email','email'],['mobile','Mobile','tel']]},
      {k:'billing',l:'Billing contact',t:'rows',c:[['name','Name'],['email','Email','email'],['mobile','Mobile','tel']]}]},
    {k:'hours',t:'Hours & specials',f:[
      {k:'open',l:'Open hours',t:'week',req:1},
      {k:'holiday',l:'Holiday closures and special hours',t:'area',ph:'e.g. Thanksgiving Eve close 3 PM; closed Thanksgiving Day'},
      {k:'hh',l:'Happy hour (days and times)',ph:'e.g. Daily 3–6 PM'},
      {k:'specials',l:'Weekly specials',t:'rows',c:[['day','Day'],['name','Name'],['deal','Deal'],['hours','Hours']]},
      {k:'discounts',l:'Standing discounts',t:'area',ph:'e.g. 10% military & veterans; employee shift meal 30%'}]},
    {k:'team',t:'Team & roles',f:[
      {k:'managers',l:'Managers / GMs / leads',t:'rows',req:1,c:[['name','Name'],['role','Role'],['email','Email','email'],['mobile','Mobile','tel']]},
      {k:'jobs',l:'Job titles used (FOH and BOH)',t:'area',ph:'e.g. Server, Bartender, Cashier, Runner, Busser, Line Cook, Prep, Dishwasher'},
      {k:'staffsrc',l:'Where is the staff list kept today?',t:'select',o:['Toast','7shifts','HotSchedules','Homebase','Spreadsheet','Other']},
      {k:'labor',l:'Labor % target',t:'number',ph:'e.g. 24'},
      {k:'payper',l:'Pay period',t:'select',o:['Weekly','Every 2 weeks','Twice a month','Monthly']},
      {k:'wkstart',l:'Work week starts on',t:'select',o:window.OB_DAYS},
      {k:'payroll',l:'Payroll provider',ph:'e.g. Toast Payroll, ADP, Gusto'},
      {k:'ptax',l:'Employer payroll tax % for true labor cost (if known)',t:'number',ph:'e.g. 13.6 — we can work it out from a payroll summary'},
      {k:'salaried',l:'Salaried staff to leave out of labor %',ph:'e.g. GM and kitchen manager'},
      {k:'wages',l:'Who may see wages and pay?',t:'select',o:['Owners only','Owners and GM','Owners, GM and assistant GM']}]},
    {k:'pos',t:'POS & sales',f:[
      {k:'pos',l:'POS system',t:'select',req:1,o:['Toast','Square','Clover','Lightspeed','SpotOn','Other']},
      {k:'posloc',l:'POS location / restaurant name as shown in the POS',req:1},
      {k:'posid',l:'Toast restaurant ID or location GUID (if known)',ph:'Shown in Toast Web → Account; not a password'},
      {k:'api',l:'Toast API / partner access',t:'select',o:['Not started','Requested','Approved','Not available']},
      {k:'rep',l:'POS rep (name, email, phone)'},
      {k:'olo',l:'Online ordering',t:'select',o:['Yes – POS online ordering','Yes – other service','No']},
      {k:'delivery',l:'Delivery services',t:'multi',o:['DoorDash','Uber Eats','Grubhub','Postmates','Own delivery','None']},
      {k:'cats',l:'Sales categories (food vs bar)',t:'area',ph:'List each POS sales category and whether it counts as Food, Bar or Other'},
      {k:'rc',l:'Revenue centers / dining areas in the POS',t:'area'},
      {k:'gift',l:'Gift cards',t:'select',o:['POS gift cards','Other gift card provider','No gift cards']},
      {k:'loyal',l:'Loyalty / club program (name and signup link)'},
      {k:'history',l:'Import sales history starting from',t:'date'}]},
    {k:'cash',t:'Cash drawers & tips',m:['audit','tips'],f:[
      {k:'drawers',l:'Cash drawers',t:'rows',req:1,c:[['name','Drawer name'],['bank','Starting bank $','number'],['who','Who closes it']]},
      {k:'barcash',l:'Bar drawer: bartender starts with',t:'select',o:['House bank','Own cash ($0 bank)','No bar drawer']},
      {k:'tipmodel',l:'How tips are shared',t:'select',req:1,o:['Tip-out by percent of sales','Tip pool','Both','No tip sharing']},
      {k:'tipk',l:'Kitchen tip-out (% of food sales)',t:'number'},
      {k:'tipr',l:'Runner tip-out (%)',t:'number'},{k:'tipb',l:'Busser tip-out (%)',t:'number'},
      {k:'tipbar',l:'Bar tip-out (% of bar sales)',t:'number'},
      {k:'pool',l:'Kitchen tip pool rules',t:'area',ph:'e.g. split by hours × seniority tier; paid weekly'},
      {k:'audit',l:'Who counts drawers and tip bags each morning?'},
      {k:'auditby',l:'Counts should be finished by',t:'time'}]},
    {k:'sched',t:'Scheduling',m:['sched'],f:[
      {k:'app',l:'Scheduling app',t:'select',o:['7shifts','Toast Scheduling','HotSchedules','Homebase','When I Work','Paper / spreadsheet','None']},
      {k:'want',l:'Want to build schedules in HQ?',t:'select',o:['Yes','Maybe later','No']},
      {k:'enforce',l:'Use Toast schedule enforcement (block early clock-ins)?',t:'select',o:['Yes','No','Not sure']},
      {k:'appid',l:'Scheduling app location ID (if known)'},
      {k:'clockin',l:'Early clock-in allowed (minutes)',t:'number',ph:'e.g. 5'},
      {k:'notify',l:'How staff hear about schedule changes',t:'multi',o:['Email','Text','App notification','Posted schedule']},
      {k:'post',l:'Print a weekly schedule to post?',t:'select',o:['Yes','No']}]},
    {k:'inv',t:'Vendors, inventory & costs',m:['invoices','products'],f:[
      {k:'food',l:'Food vendors',t:'rows',c:[['name','Vendor'],['rep','Rep'],['email','Email','email'],['phone','Phone','tel'],['how','Invoices by (portal / email / paper)']]},
      {k:'bar',l:'Bar / beverage vendors',t:'rows',c:[['name','Vendor'],['rep','Rep'],['email','Email','email'],['phone','Phone','tel'],['how','Invoices by (portal / email / paper)']]},
      {k:'ingest',l:'Read vendor invoices into HQ automatically?',t:'select',o:['Yes – all vendors','Yes – some vendors','Not now']},
      {k:'portals',l:'Vendors with online portals we can pull invoices from',t:'area',ph:'e.g. Allied/Reyes, US Foods, Sysco, SipMarket, Southern Glazer\'s — you add us as a user, never share passwords'},
      {k:'emailinv',l:'Vendors that email invoices (PDF)',t:'area',ph:'We set up an invoice inbox and read them in'},
      {k:'paperinv',l:'Vendors with paper invoices only — who photographs them, and how often?',t:'area'},
      {k:'invuse',l:'What should invoices feed?',t:'multi',o:['Food cost %','Bar / pour cost %','Price-change alerts','Vendor spend by month','Product catalog for counts','Accounts payable list']},
      {k:'ap',l:'Invoice inbox (e.g. ap@yourdomain.com)',t:'email'},
      {k:'count',l:'Inventory counts',t:'select',o:['Weekly','Every 2 weeks','Monthly','Not counted yet']},
      {k:'areas',l:'Storage / count areas',t:'area',ph:'e.g. Walk-in, Freezer, Dry storage, Bar well, Back bar, Beer cooler'},
      {k:'foodpct',l:'Food cost % target',t:'number'},{k:'pourpct',l:'Pour cost % target',t:'number'},
      {k:'sheets',l:'Spreadsheets we should move into the app',t:'area',ph:'File names and what each tracks'}]},
    {k:'menu',t:'Menus & pricing',m:['products','marketing'],f:[
      {k:'menus',l:'Menus',t:'rows',c:[['name','Menu (e.g. Lunch, Dinner, Happy Hour, Kids)'],['link','Link or file name']]},
      {k:'printer',l:'Printer and paper for in-house menus'},
      {k:'pricing',l:'Who approves price changes?'}]},
    {k:'tv',t:'TV screens',m:['screens'],f:[
      {k:'tvs',l:'Screens',t:'rows',c:[['name','Name (e.g. TV 1 Menu)'],['where','Where it hangs'],['use','Use (menu / promo / sports)'],['dev','Device (Fire Stick, smart TV…)'],['orient','Landscape or portrait']]},
      {k:'signage',l:'Current signage service',t:'select',o:['None','OptiSigns','Yodeck','ScreenCloud','Other']},
      {k:'tvhours',l:'Screens should be on',ph:'e.g. 10:30 AM – 9:30 PM'}]},
    {k:'brand',t:'Brand & marketing',f:[
      {k:'logo',l:'Logo files (link)',t:'url',req:1},
      {k:'appname',l:'Name for your HQ app (what staff see)',ph:'e.g. The Cut HQ'},
      {k:'appicon',l:'App icon — logo file or idea (link)',t:'url',ph:'Square logo works best'},
      {k:'colors',l:'Brand colors',ph:'e.g. Navy #0E2142, Gold #F4C462'},
      {k:'fonts',l:'Fonts'},
      {k:'vibe',l:'Look and feel',t:'area',ph:'e.g. Vintage nautical, hand-painted signs'},
      {k:'fb',l:'Facebook page',t:'url'},{k:'ig',l:'Instagram handle'},{k:'google',l:'Google Business profile',t:'url'},{k:'yelp',l:'Yelp page',t:'url'},
      {k:'social',l:'Social scheduler',t:'select',o:['Metricool','Meta Business Suite','Later','Hootsuite','None']},
      {k:'emailmk',l:'Guest email tool',t:'select',o:['Toast Marketing','Mailchimp','Constant Contact','Klaviyo','None']},
      {k:'reviews',l:'How you want review replies handled',t:'area'}]},
    {k:'events',t:'Events & reservations',m:['events'],f:[
      {k:'res',l:'Reservations',t:'select',o:['Not taken','Phone only','Toast Tables','OpenTable','Resy','Yelp','Other']},
      {k:'areas',l:'Dining areas',t:'rows',c:[['name','Area'],['tables','Tables','number'],['seats','Seats','number']]},
      {k:'cap',l:'Total seating capacity',t:'number'},
      {k:'music',l:'Live music (nights and times)'},
      {k:'private',l:'Private events / catering inquiry link',t:'url'},
      {k:'club',l:'Wine club or membership program',t:'area'}]},
    {k:'mail',t:'Email, domain & alerts',f:[
      {k:'provider',l:'Email provider',t:'select',req:1,o:['Microsoft 365','Google Workspace','Other']},
      {k:'domain',l:'Domain',req:1,ph:'e.g. yourrestaurant.com'},
      {k:'dns',l:'Where the domain\'s DNS is managed',t:'select',o:['GoDaddy','Squarespace','Cloudflare','Google / Squarespace Domains','Namecheap','Other','Not sure']},
      {k:'sender',l:'Address app emails should come from',t:'email',ph:'e.g. info@yourrestaurant.com'},
      {k:'subdomain',l:'App address you want',ph:'e.g. hq.yourrestaurant.com'},
      {k:'alerts',l:'Who gets which alerts',t:'rows',c:[['alert','Alert (daily audit, bookings, price changes, TV offline…)'],['email','Email','email'],['mobile','Text to','tel']]}]},
    {k:'access',t:'Access & go-live',f:[
      {k:'grant',l:'Access you can give us (you add us as a user — never send passwords)',t:'multi',o:['POS: add Claude/HQ as a user','Scheduling app: admin user','Email: shared mailbox access','DNS: add records for us','Social accounts: add us as a manager','Vendor portals: add a read-only user','Payroll: report access only']},
      {k:'golive',l:'Target go-live date',t:'date'},
      {k:'notes',l:'Anything else we should know',t:'area'}]}];

window.OB_SEL=function(d){ const core=window.OB_MODS.filter(m=>m.core).map(m=>m.k); const pick=((d&&d.plan&&d.plan.mods)||[]); return new Set(core.concat(Array.isArray(pick)?pick:[])); };
window.OB_VISIBLE=function(d){ const sel=window.OB_SEL(d); return window.OB_Q.filter(s=>!s.m||s.m.some(k=>sel.has(k))); };
window.OB_MODS_HTML=function(nm,v,esc,attr){ attr=attr||'data-m'; const sel=new Set(Array.isArray(v)?v:[]); const row=(m,core)=>`<label class="obmod${core?' core':''}"><input type="checkbox" ${attr}="${nm}" value="${m.k}"${core||sel.has(m.k)?' checked':''}${core?' disabled':''}><span><b>${esc(m.t)}</b><small>${esc(m.d)}</small></span></label>`;
  return `<div class="obmods"><div class="obmodh">Basics <span>Included</span></div>${window.OB_MODS.filter(m=>m.core).map(m=>row(m,true)).join('')}<div class="obmodh">Add-ons <span>Choose any</span></div>${window.OB_MODS.filter(m=>!m.core).map(m=>row(m,false)).join('')}</div>`; };
