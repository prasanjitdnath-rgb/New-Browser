package com.pj.browser

/**
 * UC Browser-style web page theme engine (Night Mode, Eye Protection, Sky Blue, Soft Pink)
 * and UC Reader / PreRead article extractor.
 */
object UCTheme {

    fun themeScript(theme: String): String {
        val safe = when (theme) {
            "night", "eye_protect", "sky_blue", "pink" -> theme
            else -> "classic"
        }
        return THEME_JS.replace("__THEME__", safe)
    }

    /** Live-toggle theme on an already loaded page without reloading. */
    fun applyLive(theme: String): String =
        "window.__pjUcApplyTheme&&window.__pjUcApplyTheme('${when (theme) { "night", "eye_protect", "sky_blue", "pink" -> theme; else -> "classic" }}')"

    /** Toggle UC Reader Mode on the current web page. */
    const val TOGGLE_READER_JS: String = """
(function(){
  var existing=document.getElementById('__pj_uc_reader');
  if(existing){
    existing.remove();
    document.documentElement.style.overflow='';
    return 'off';
  }
  var candidates=Array.prototype.slice.call(document.querySelectorAll('article, main, [role="main"], .post-content, .article-content, .entry-content, #content, .content'));
  var best=null, bestScore=0;
  if(!candidates.length) candidates=Array.prototype.slice.call(document.querySelectorAll('div, section'));
  for(var i=0;i<candidates.length;i++){
    var el=candidates[i];
    if(!el||el.offsetHeight<100) continue;
    var ps=el.querySelectorAll('p');
    var len=0;
    for(var j=0;j<ps.length;j++){ len+=(ps[j].innerText||'').trim().length; }
    if(len===0) len=(el.innerText||'').trim().length*0.4;
    if(len>bestScore){ bestScore=len; best=el; }
  }
  if(!best||bestScore<120){
    best=document.body;
  }
  var title=document.title||'Reader Mode';
  var blocks=[];
  var nodes=best.querySelectorAll('h1,h2,h3,p,blockquote,pre,ul,ol,img');
  if(nodes.length<3){
    var txt=(best.innerText||'').split(/\n{2,}/);
    for(var k=0;k<txt.length;k++){
      var s=txt[k].trim();
      if(s.length>15) blocks.push('<p>'+s.replace(/</g,'&lt;')+'</p>');
    }
  } else {
    var seen=new Set();
    for(var m=0;m<nodes.length;m++){
      var n=nodes[m], tg=n.tagName;
      if(tg==='IMG'){
        var src=n.currentSrc||n.src||'';
        if(src&&src.indexOf('http')===0&&(n.naturalWidth||200)>=120){
          blocks.push('<img src="'+src.replace(/"/g,'&quot;')+'" style="max-width:100%;height:auto;border-radius:10px;margin:14px 0;display:block">');
        }
        continue;
      }
      var t=(n.innerText||'').trim();
      if(t.length<4||seen.has(t)) continue;
      seen.add(t);
      if(tg==='H1'||tg==='H2'||tg==='H3') blocks.push('<'+tg.toLowerCase()+'>'+t.replace(/</g,'&lt;')+'</'+tg.toLowerCase()+'>');
      else if(tg==='BLOCKQUOTE') blocks.push('<blockquote>'+t.replace(/</g,'&lt;')+'</blockquote>');
      else if(tg==='PRE') blocks.push('<pre>'+t.replace(/</g,'&lt;')+'</pre>');
      else blocks.push('<p>'+t.replace(/</g,'&lt;')+'</p>');
    }
  }
  if(!blocks.length) return 'empty';
  var ov=document.createElement('div');
  ov.id='__pj_uc_reader';
  var night=document.documentElement.hasAttribute('data-uc-theme')&&document.documentElement.getAttribute('data-uc-theme')==='night';
  var bg=night?'#181818':'#FBF7EE', fg=night?'#D9D9D9':'#222222', card=night?'#232326':'#F1EAD8';
  ov.style.cssText='position:fixed;inset:0;z-index:2147483647;overflow-y:auto;-webkit-overflow-scrolling:touch;background:'+bg+';color:'+fg+';font-family:Georgia,serif;padding:0 0 64px 0;';
  ov.innerHTML='<div style="position:sticky;top:0;display:flex;align-items:center;gap:8px;padding:10px 14px;background:'+card+';border-bottom:1px solid rgba(128,128,128,.2);font-family:sans-serif;z-index:2">'
    +'<span style="font-weight:700;font-size:14px;flex:1">UC Reader</span>'
    +'<button id="__uc_r_dec" style="border:0;background:rgba(128,128,128,.18);color:inherit;border-radius:8px;padding:6px 10px;font-weight:700">A-</button>'
    +'<button id="__uc_r_inc" style="border:0;background:rgba(128,128,128,.18);color:inherit;border-radius:8px;padding:6px 10px;font-weight:700">A+</button>'
    +'<button id="__uc_r_sepia" style="border:0;background:#F5ECD7;color:#222;border-radius:8px;padding:6px 10px;font-size:12px">Paper</button>'
    +'<button id="__uc_r_dark" style="border:0;background:#181818;color:#eee;border-radius:8px;padding:6px 10px;font-size:12px">Night</button>'
    +'<button id="__uc_r_x" style="border:0;background:#0B74E5;color:#fff;border-radius:8px;padding:6px 12px;font-weight:700">Close</button>'
    +'</div>'
    +'<article id="__uc_r_body" style="max-width:680px;margin:0 auto;padding:20px 18px;font-size:18px;line-height:1.72">'
    +'<h1 style="font-family:sans-serif;font-size:24px;line-height:1.3;margin:0 0 18px 0">'+title.replace(/</g,'&lt;')+'</h1>'
    +blocks.join('')
    +'</article>';
  document.documentElement.appendChild(ov);
  document.documentElement.style.overflow='hidden';
  var sz=18, body=document.getElementById('__uc_r_body');
  document.getElementById('__uc_r_dec').onclick=function(){ sz=Math.max(13,sz-2); body.style.fontSize=sz+'px'; };
  document.getElementById('__uc_r_inc').onclick=function(){ sz=Math.min(28,sz+2); body.style.fontSize=sz+'px'; };
  document.getElementById('__uc_r_sepia').onclick=function(){ ov.style.background='#FBF7EE'; ov.style.color='#222222'; };
  document.getElementById('__uc_r_dark').onclick=function(){ ov.style.background='#181818'; ov.style.color='#D9D9D9'; };
  document.getElementById('__uc_r_x').onclick=function(){ ov.remove(); document.documentElement.style.overflow=''; };
  return 'on';
})()
"""

    private const val THEME_JS: String = """
(function(){
  if(location.protocol==='file:'||location.protocol==='about:'||location.protocol==='pj:') return;
  var STYLE_ID='__pj_uc_theme_css';
  var css={
    night: 'html,body{background:#181818!important;color:#d9d9d9!important}'
      +'body *:not(video):not(img):not(canvas):not(svg):not(path):not([data-pj-keep]){background-color:transparent!important;color:#d9d9d9!important;border-color:rgba(204,204,204,.18)!important;text-shadow:none!important;box-shadow:none!important}'
      +'div,section,article,main,header,footer,nav,aside,form,ul,ol,li,table,tr,td,th,input,textarea,select,button{background-color:#181818!important}'
      +'a,a *{color:#7ab7ff!important} a:visited,a:visited *{color:#b19cd9!important}'
      +'img,video,canvas{-webkit-filter:brightness(0.84)!important;filter:brightness(0.84)!important}'
      +'input,textarea,select{background:#242529!important;color:#e6e6e6!important;border:1px solid rgba(255,255,255,.16)!important}',
    eye_protect: 'html,body{background:#cce5d4!important;color:#1f2a22!important}'
      +'div,section,article,main,header,footer,nav,aside,table,tr,td,th{background-color:#cce5d4!important;color:#1f2a22!important;border-color:#a3c4a2!important}'
      +'input,textarea,select{background:#dcefe2!important;color:#1f2a22!important;border-color:#a3c4a2!important}',
    sky_blue: 'html,body{background:#cee0e7!important;color:#18262e!important}'
      +'div,section,article,main,header,footer,nav,aside,table,tr,td,th{background-color:#cee0e7!important;color:#18262e!important;border-color:#94adc0!important}'
      +'input,textarea,select{background:#dfecf2!important;color:#18262e!important;border-color:#94adc0!important}',
    pink: 'html,body{background:#fff5f8!important;color:#2e1d24!important}'
      +'div,section,article,main,header,footer,nav,aside,table,tr,td,th{background-color:#fff5f8!important;color:#2e1d24!important;border-color:#e4abb6!important}'
      +'input,textarea,select{background:#fff9fb!important;color:#2e1d24!important;border-color:#e4abb6!important}'
  };
  function apply(name){
    try{
      var old=document.getElementById(STYLE_ID);
      if(old) old.remove();
      if(!name||name==='classic'||!css[name]){
        document.documentElement.removeAttribute('data-uc-theme');
        return;
      }
      document.documentElement.setAttribute('data-uc-theme',name);
      var st=document.createElement('style');
      st.id=STYLE_ID;
      st.textContent=css[name];
      (document.head||document.documentElement).appendChild(st);
    }catch(e){}
  }
  window.__pjUcApplyTheme=apply;
  var cur='__THEME__';
  if(cur!=='classic'){
    if(document.documentElement) apply(cur);
    document.addEventListener('DOMContentLoaded',function(){ apply(cur); });
  }
})();
"""
}
