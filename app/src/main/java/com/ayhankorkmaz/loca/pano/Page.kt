package com.ayhankorkmaz.loca.pano

import com.ayhankorkmaz.loca.data.I18n
import com.ayhankorkmaz.loca.data.Markets
import com.ayhankorkmaz.loca.data.Store
import com.ayhankorkmaz.loca.data.TvApp

/** Telefonda açılan pano sayfası. */
object Page {
    enum class Notice { NONE, SENT, SAVED, RESTORED, RESTORE_FAIL }

    private fun esc(s: String?) = (s ?: "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private const val CSS = """
*{box-sizing:border-box}body{margin:0 auto;font-family:-apple-system,Roboto,sans-serif;background:#0F2236;color:#fff;padding:20px;max-width:560px}
h1{font-family:Georgia,serif;font-weight:400;color:#FAC775;margin:2px 0 16px;font-size:22px}
.card{background:#F4E3C9;color:#412402;border-radius:18px;padding:16px;margin-bottom:14px}
textarea,input{width:100%;font-size:18px;border:0;border-radius:10px;padding:12px;margin:6px 0;background:#FFF3A8;color:#412402;font-family:inherit}
textarea{min-height:96px;font-family:Georgia,serif}
button,.btn{display:block;text-align:center;text-decoration:none;width:100%;font-size:18px;border:0;border-radius:12px;padding:14px;background:#B3261E;color:#fff;margin-top:6px}
.chips{display:flex;flex-wrap:wrap;gap:8px;margin:4px 0 8px}.chips span{background:#FAC775;color:#633806;border-radius:99px;padding:8px 12px;font-size:15px;cursor:pointer}
.ok{background:#1D9E75;color:#fff;border-radius:12px;padding:12px;margin-bottom:14px}.bad{background:#B3261E;color:#fff;border-radius:12px;padding:12px;margin-bottom:14px}
details{color:#B5D4F4;margin-bottom:6px}summary{padding:10px 0;font-size:17px}.muted{font-size:13px;color:#854F0B}
.ghost{background:transparent;color:#993C1D;border:1px solid #D85A30}
label{display:block;font-size:13px;color:#854F0B;margin-top:8px}
.brand{display:flex;align-items:center;gap:12px;margin:2px 0 6px}.brand b{font-size:32px;color:#F4E3C9;letter-spacing:-.5px}
.dev{text-align:center;font-size:14px;color:#B5D4F4;margin:26px 0 8px}.dev a{color:#FAC775;text-decoration:none;font-weight:600}
.tip{font-size:13px;color:#B5D4F4;margin:10px 2px 18px}
"""

    private const val LOGO = """<svg width="40" height="40" viewBox="0 0 120 120" aria-hidden="true"><rect width="120" height="120" rx="28" fill="#B3261E"/><rect x="40" y="30" width="54" height="40" rx="8" fill="#F4E3C9"/><circle cx="82" cy="40" r="5" fill="#FAC775"/><path d="M28 28 V92 H92" fill="none" stroke="#FAC775" stroke-width="12" stroke-linecap="round" stroke-linejoin="round"/></svg>"""

    private const val BRAND = """<div class=brand>$LOGO<b>Loca</b></div>"""

    private fun dev() = """<div class=dev>${I18n.s.developer}: <a href="https://x.com/ayhankorkmaz_" target="_blank" rel="noopener">Ayhan Korkmaz ↗</a></div>"""

    private fun head() = """<!doctype html><html lang="${I18n.s.code}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Loca</title><style>$CSS</style></head><body>$BRAND"""

    fun form(token: String, apps: List<TvApp>, notice: Notice = Notice.NONE, open: String? = null): String {
        val s = I18n.s
        val st = Store.settings.value
        val current = Store.message.value
        val k = """<input type=hidden name=k value="$token">"""
        val banner = when (notice) {
            Notice.SENT -> "<div class=ok>${s.pSent}</div>"
            Notice.SAVED -> "<div class=ok>${s.pSaved}</div>"
            Notice.RESTORED -> "<div class=ok>${s.pRestored}</div>"
            Notice.RESTORE_FAIL -> "<div class=bad>${s.pRestoreFail}</div>"
            Notice.NONE -> ""
        }
        val chips = s.pChips.joinToString("\n") { (label, text) -> """<span data-t="${esc(text)}">${esc(label)}</span>""" }
        val lines = apps.filter { it.pkg !in st.hidden }.joinToString("\n") { a ->
            """<label>${esc(a.label)}</label><input name="l_${esc(a.pkg)}" maxlength=60 placeholder="${esc(a.brand.line)}" value="${esc(st.lines[a.pkg])}">"""
        }
        fun openAttr(id: String) = if (open == id) " open" else ""
        return """${head()}
<h1>${s.pTitle}</h1>
$banner
<form class=card method=post action="/gonder">$k
<div class=chips>$chips</div>
<textarea id=t name=text maxlength=140 placeholder="${esc(s.pPlaceholder)}"></textarea>
<input id=f name=from maxlength=24 placeholder="${esc(s.pFrom)}">
<button>${s.pSend}</button>
<div class=muted>${if (current != null) esc(s.pCurrent) + esc(current.text) else s.pNone}</div>
</form>
${if (current != null) "<form method=post action=\"/sil\">$k<button class=ghost>${s.pRemove}</button></form>" else ""}

<details${openAttr("ayar")}><summary>${s.settings}</summary>
<form class=card method=post action="/ayar">$k
<label>${s.pName}</label><input name=name maxlength=24 value="${esc(st.name)}">
<label>${s.cityRow}</label><input name=city maxlength=40 placeholder="${esc(s.automatic)}" value="${esc(st.city)}">
<label>${s.marketsRow}</label><input name=markets maxlength=120 placeholder="${esc(Markets.DEFAULT)}" value="${esc(st.markets)}">
<div class=muted>${esc(s.pMarketsHelp)}</div>
<button>${s.save}</button>
<div class=muted>${esc(s.pSettingsHelp)}</div>
</form></details>

<details${openAttr("slogan")}><summary>${s.pLinesTitle}</summary>
<form class=card method=post action="/slogan">$k
<div class=muted>${esc(s.pLinesHelp)}</div>
$lines
<button>${s.save}</button>
</form></details>

<details${openAttr("yedek")}><summary>${s.pBackupTitle}</summary>
<div class=card>
<a class=btn href="/yedek?k=$token">${s.pDownload}</a>
<form method=post action="/geri" style="margin-top:14px">$k
<div class=muted>${esc(s.pRestoreHelp)}</div>
<input type=file id=file accept=".json,application/json">
<textarea id=json name=json placeholder="{ ... }"></textarea>
<button>${s.pRestore}</button>
</form></div></details>

<div class=tip>${esc(s.pMoreOnTv)}</div>
${dev()}
<script>
var t=document.getElementById('t'),f=document.getElementById('f');
document.querySelectorAll('[data-t]').forEach(function(e){e.onclick=function(){t.value=e.getAttribute('data-t')}});
f.value=localStorage.getItem('from')||'';f.onchange=function(){localStorage.setItem('from',f.value)};
document.getElementById('file').onchange=function(e){var r=new FileReader();r.onload=function(){document.getElementById('json').value=r.result};r.readAsText(e.target.files[0])};
</script>
</body></html>"""
    }

    fun denied(): String = """${head()}<div class=card>${I18n.s.pDenied}</div>${dev()}</body></html>"""
}
