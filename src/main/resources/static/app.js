var s = { vizita: null, receta: null, paralajmerimet: [], vendimet: {} };
var ilacet = [];

function $(id) { return document.getElementById(id); }
function esc(t) { return String(t == null ? '' : t).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
function gjendjaVizites(g) { return g === 'NE_PROCES' ? 'Në proces' : g === 'E_MBYLLUR' ? 'E mbyllur' : g; }
function gjendjaRecetes(g) {
  return { E_LESHUAR: 'Lëshuar, ende pa dhënë', E_DHENE_PJESERISHT: 'Dhënë një pjesë', E_DHENE_PLOTESISHT: 'Dhënë krejt', E_ANULUAR: 'Anuluar', E_PERFUNDUAR: 'Përfunduar' }[g] || g;
}
// emrat e vendimeve ashtu si i kupton perdoruesi
function emriVendimit(v) {
  return { VAZHDON: 'mjeku e lejoi', NDRYSHON: 'mjeku kërkoi ndryshim', ANULON: 'mjeku e anuloi' }[v] || v;
}
function emratEVendimeve(tekst) {
  if (!tekst) { return '-'; }
  return tekst.split(', ').map(emriVendimit).join(', ');
}
function ngjyraRecetes(g) { return g === 'E_ANULUAR' ? 'kuqe' : (g === 'E_DHENE_PLOTESISHT' ? 'jeshile' : (g === 'E_DHENE_PJESERISHT' ? 'portokalli' : '')); }

function api(metoda, url, trupi) {
  var o = { method: metoda, headers: {} };
  if (trupi !== undefined) { o.headers['Content-Type'] = 'application/json'; o.body = JSON.stringify(trupi); }
  return fetch(url, o).then(function (r) {
    return r.text().then(function (t) {
      var j = null; try { j = JSON.parse(t); } catch (e) { }
      return { ok: r.ok, status: r.status, json: j };
    });
  });
}
function mesazhGabimi(r) { return (r.json && r.json.mesazhi) ? r.json.mesazhi : ('Gabim ' + r.status); }

function ditar(moduli, tekst, ok) {
  var d = $('ditari');
  if (d.querySelector('.bosh')) { d.innerHTML = ''; }
  var koha = new Date().toLocaleTimeString('sq-AL');
  var div = document.createElement('div');
  div.className = 'hyrje ' + (ok ? 'd-ok' : 'd-gabim');
  div.innerHTML = '<div class="koha">' + koha + '</div><div class="tekst"><span class="moduli">' + esc(moduli) + ':</span> ' + esc(tekst) + '</div>';
  d.insertBefore(div, d.firstChild);
}
function kuti(klasa, html) { return '<div class="kuti ' + klasa + '">' + html + '</div>'; }

/* 1. alergjia */
$('btnAlergji').onclick = function () {
  api('POST', '/api/klinik/pacientet/' + idPacienti() + '/te-dhena', {
    lloji: 'ALERGJI', substanca: $('alSubstanca').value, ashpersia: $('alAshpersia').value,
    reaksioni: $('alReaksioni').value, statusi: 'aktive'
  }).then(function (r) {
    if (r.ok) {
      $('rezAlergji').innerHTML = kuti('ok', 'Alergjia ndaj ' + esc($('alSubstanca').value) + ' u regjistrua.');
      ditar('Kartela Klinike', 'u ruajt alergjia ndaj ' + $('alSubstanca').value + ' te pacienti ' + idPacienti(), true);
    } else {
      $('rezAlergji').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Kartela Klinike', 'alergjia nuk u ruajt: ' + mesazhGabimi(r), false);
    }
  });
};

/* 2. vizita */
function shfaqVizite(v, vendi) {
  var html = '<b>Vizita nr. ' + v.id + '</b> · ' + esc(v.arsyeja) + ' · <span class="etiketa ' + (v.gjendja === 'E_MBYLLUR' ? 'kuqe' : 'jeshile') + '">' + gjendjaVizites(v.gjendja) + '</span><br>Mjeku: ' + esc(v.mjeku) + ' · ' + esc(v.institucioni);
  if (v.diagnozat.length) {
    html += '<br>Diagnozat: ' + v.diagnozat.map(function (d) { return esc(d.kodiICD10) + ' ' + esc(d.pershkrimi); }).join('; ');
  }
  if (v.korrigjimet.length) {
    html += '<br>Korrigjimet: ' + v.korrigjimet.map(function (k) { return esc(k.tekstiIRi) + ' (' + esc(k.arsyeja) + ')'; }).join('; ');
  }
  $(vendi).innerHTML = kuti('ok', html);
}
$('btnVizite').onclick = function () {
  api('POST', '/api/klinik/vizitat', { idPacienti: idPacienti(), idMjeku: 1, idInstitucioni: 1, arsyeja: $('vizArsyeja').value }).then(function (r) {
    if (r.ok) {
      s.vizita = r.json; s.receta = null; s.paralajmerimet = []; s.vendimet = {};
      shfaqVizite(r.json, 'rezVizite');
      $('rezRecete').innerHTML = ''; $('rezVizita2').innerHTML = '';
      $('rezDhenie').innerHTML = '<span class="bosh">Fillimisht shkruaj një recetë (hapi 3).</span>';
      ditar('Kartela Klinike', 'u hap vizita nr. ' + r.json.id + ' (Në proces)', true);
    } else {
      $('rezVizite').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Kartela Klinike', mesazhGabimi(r), false);
    }
  });
};

/* 3. receta */
function riDheniReceten() {
  var html = '';
  if (s.receta) {
    html += '<table><tr><th>Ilaçi</th><th>Sasia</th><th>Mbetet</th></tr>';
    s.receta.rreshtat.forEach(function (r) { html += '<tr><td>' + esc(r.ilaci) + '</td><td>' + r.sasia + '</td><td>' + r.sasiaEMbetur + '</td></tr>'; });
    html += '</table>Gjendja e recetës: <span class="etiketa ' + ngjyraRecetes(s.receta.gjendja) + '">' + gjendjaRecetes(s.receta.gjendja) + '</span> · vlen deri: ' + esc(String(s.receta.vlefshmeriaDeri).substring(0, 10));
  }
  return html;
}
function shfaqRezultatin() {
  var h = '';
  if (!s.paralajmerimet.length) {
    h += kuti('ok', 'Receta është e sigurt dhe u ruajt.');
  } else {
    s.paralajmerimet.forEach(function (p) {
      var vendimi = s.vendimet[p.id];
      var emri = p.lloji === 'ALERGJI' ? 'pacienti është alergjik' : 'dy ilaçe nuk shkojnë bashkë';
      var blloku = '<b>Kujdes: ' + emri + '</b><br>' + esc(p.mesazhi);
      if (vendimi) {
        blloku += '<br>Vendimi: <b>' + esc(emriVendimit(vendimi)) + '</b>';
      } else {
        blloku += '<label>Pse e lejon? (shkruhet vetëm kur zgjedh "Vazhdo")</label><input type="text" id="arsye' + p.id + '">' +
          '<button onclick="vendos(' + p.id + ',\'VAZHDON\')">Vazhdo, e lejoj</button>' +
          '<button class="dytesor" onclick="vendos(' + p.id + ',\'NDRYSHON\')">Do ta ndryshoj recetën</button>' +
          '<button class="rrezik" onclick="vendos(' + p.id + ',\'ANULON\')">Anulo recetën</button>';
      }
      h += kuti('kujdes', blloku);
    });
  }
  $('rezRecete').innerHTML = h + riDheniReceten();
  shfaqDhenien();
}
$('btnRecete').onclick = function () {
  if (!s.vizita) { $('rezRecete').innerHTML = kuti('gabim', 'Fillimisht hap një vizitë (hapi 2).'); return; }
  var rreshtat = [];
  ilacet.forEach(function (i) { if ($('il' + i.id).checked) { rreshtat.push({ idIlaci: i.id, doza: '1x3', sasia: parseInt($('sa' + i.id).value, 10) || 1 }); } });
  if (!rreshtat.length) { $('rezRecete').innerHTML = kuti('gabim', 'Zgjidh të paktën një ilaç.'); return; }
  api('POST', '/api/recetat/kontrollo', { idPacienti: idPacienti(), idMjeku: 1, idVizite: s.vizita.id, rreshtat: rreshtat }).then(function (r) {
    if (r.ok) {
      s.receta = r.json.receta; s.paralajmerimet = r.json.paralajmerimet; s.vendimet = {};
      shfaqRezultatin();
      ditar('Recetat', 'moduli pyeti Kartelën Klinike për alergjitë e pacientit dhe kontrolloi recetën', true);
      ditar('Recetat', r.json.kaRrezik ? ('u gjetën ' + r.json.paralajmerimet.length + ' kujdes (alergji ose ndërveprim)') : 'nuk u gjet rrezik', r.json.kaRrezik ? false : true);
    } else {
      $('rezRecete').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Recetat', 'kontrolli u refuzua: ' + mesazhGabimi(r), false);
    }
  });
};
function vendos(id, vendimi) {
  var arsyeja = $('arsye' + id) ? $('arsye' + id).value : '';
  api('POST', '/api/recetat/paralajmerimet/' + id + '/vendim', { vendimi: vendimi, arsyeja: arsyeja }).then(function (r) {
    if (r.ok) {
      s.receta = r.json; s.vendimet[id] = vendimi;
      shfaqRezultatin();
      ditar('Recetat', '' + emriVendimit(vendimi) + (vendimi === 'ANULON' ? ' (receta u anulua)' : ''), true);
    } else {
      $('rezRecete').insertAdjacentHTML('afterbegin', kuti('gabim', esc(mesazhGabimi(r))));
      ditar('Recetat', 'vendimi u refuzua: ' + mesazhGabimi(r), false);
    }
  });
}

/* 4. dhënia */
function shfaqDhenien() {
  if (!s.receta) { return; }
  var h = '<table><tr><th>Ilaçi</th><th>Sasia e shkruar</th><th>Mbetet pa dhënë</th><th>Sa jep tani</th><th></th></tr>';
  s.receta.rreshtat.forEach(function (r) {
    h += '<tr><td>' + esc(r.ilaci) + '</td><td>' + r.sasia + '</td><td>' + r.sasiaEMbetur + '</td>' +
      '<td><input type="number" id="dhe' + r.id + '" value="5" min="1" style="width:70px"></td>' +
      '<td><button onclick="jepIlacin(' + r.id + ')" style="margin:0">Jep</button></td></tr>';
  });
  h += '</table><div id="msgDhenie"></div>Gjendja e recetës: <span class="etiketa ' + ngjyraRecetes(s.receta.gjendja) + '">' + gjendjaRecetes(s.receta.gjendja) + '</span>';
  $('rezDhenie').innerHTML = h;
}
function jepIlacin(idRresht) {
  var sasia = parseInt($('dhe' + idRresht).value, 10) || 0;
  api('POST', '/api/recetat/dhenie', { idRreshti: idRresht, idBarnatore: 1, sasia: sasia, dataOra: new Date().toISOString().substring(0, 19) }).then(function (r) {
    if (r.ok) {
      s.receta = r.json;
      shfaqRezultatin();
      ditar('Recetat', 'barnatorja dha ' + sasia + ' njësi, gjendja: ' + gjendjaRecetes(r.json.gjendja), true);
    } else {
      $('msgDhenie').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Recetat', 'dhënia u refuzua: ' + mesazhGabimi(r), false);
    }
  });
}

/* 5. diagnoza / mbyllja / korrigjimi */
function veprimVizite(url, trupi, mesazhi) {
  if (!s.vizita) { $('rezVizita2').innerHTML = kuti('gabim', 'Fillimisht hap një vizitë (hapi 2).'); return; }
  api('POST', url, trupi).then(function (r) {
    if (r.ok) {
      s.vizita = r.json;
      shfaqVizite(r.json, 'rezVizita2');
      ditar('Kartela Klinike', mesazhi, true);
    } else {
      $('rezVizita2').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Kartela Klinike', 'refuzuar: ' + mesazhGabimi(r), false);
    }
  });
}
$('btnDiagnoze').onclick = function () {
  if (!s.vizita) { veprimVizite('', {}, ''); return; }
  veprimVizite('/api/klinik/vizitat/' + s.vizita.id + '/diagnozat', { kodiICD10: $('diKodi').value, pershkrimi: $('diPershkrimi').value, statusi: 'aktive' }, 'u shtua diagnoza ' + $('diKodi').value);
};
$('btnMbyll').onclick = function () {
  if (!s.vizita) { veprimVizite('', {}, ''); return; }
  veprimVizite('/api/klinik/vizitat/' + s.vizita.id + '/mbyll?idMjeku=1', undefined, 'vizita u mbyll; historiku nuk ndryshon më');
};
$('btnKorrigjim').onclick = function () {
  if (!s.vizita) { veprimVizite('', {}, ''); return; }
  veprimVizite('/api/klinik/vizitat/' + s.vizita.id + '/korrigjime?idMjeku=1', { arsyeja: $('koArsyeja').value, tekstiIRi: $('koTeksti').value }, 'u shtua korrigjimi (diagnozat origjinale mbeten)');
};

function hartoKartelen(j) {
    var h = '<h3 style="margin-top:12px">Alergjitë</h3>';
    h += j.alergjite.length ? '<ul>' + j.alergjite.map(function (a) { return '<li>' + esc(a.substanca) + ' (' + esc(a.ashpersia) + ', ' + esc(a.reaksioni) + ')</li>'; }).join('') + '</ul>' : '<div class="bosh">Asnjë</div>';
    h += '<h3>Vizitat</h3>';
    h += j.vizitat.length ? '<table><tr><th>Nr.</th><th>Arsyeja</th><th>Gjendja</th><th>Diagnozat</th></tr>' + j.vizitat.map(function (v) {
      return '<tr><td>' + v.id + '</td><td>' + esc(v.arsyeja) + '</td><td>' + gjendjaVizites(v.gjendja) + '</td><td>' + (v.diagnozat.map(function (d) { return esc(d.kodiICD10); }).join(', ') || '-') + '</td></tr>';
    }).join('') + '</table>' : '<div class="bosh">Asnjë</div>';
    h += '<h3>Recetat (nga moduli i Recetave)</h3>';
    h += j.recetat.length ? '<table><tr><th>Receta</th><th>Vizita</th><th>Gjendja</th><th>Vendimi i mjekut</th></tr>' + j.recetat.map(function (x) {
      return '<tr><td>' + x.idRecete + '</td><td>' + x.idVizite + '</td><td><span class="etiketa ' + ngjyraRecetes(x.gjendja) + '">' + gjendjaRecetes(x.gjendja) + '</span></td><td>' + esc(emratEVendimeve(x.vendimet)) + '</td></tr>';
    }).join('') + '</table>' : '<div class="bosh">Asnjë</div>';
  return h;
}

/* 6. historiku */
$('btnHistoriku').onclick = function () {
  api('GET', '/api/klinik/pacientet/' + idPacienti() + '/historiku?idMjeku=1&arsyeja=shfaqje').then(function (r) {
    if (!r.ok) { $('rezHistoriku').innerHTML = kuti('gabim', esc(mesazhGabimi(r))); ditar('Kartela Klinike', mesazhGabimi(r), false); return; }
    $('rezHistoriku').innerHTML = hartoKartelen(r.json);
    ditar('Kartela Klinike', 'historiku u mblodh; përmbledhjet e recetave u morën nga moduli i Recetave; qasja u regjistrua', true);
  });
};
/* 0. pacienti dhe ilacet */
function idPacienti() { return $('zgjedhPacientin').value; }

function ngarkoPacientet(zgjidhId) {
  return api('GET', '/api/klinik/pacientet').then(function (r) {
    if (!r.ok) { return; }
    $('zgjedhPacientin').innerHTML = r.json.map(function (p) {
      return '<option value="' + p.id + '">' + esc(p.emri + ' ' + p.mbiemri) + ' (nr. ' + esc(p.numriPersonal) + ')</option>';
    }).join('');
    if (zgjidhId) { $('zgjedhPacientin').value = zgjidhId; }
  });
}

function ngarkoIlacet() {
  return api('GET', '/api/recetat/ilacet').then(function (r) {
    if (!r.ok) { return; }
    ilacet = r.json;
    $('listaIlaceve').innerHTML = ilacet.map(function (i) {
      return '<div class="ilace"><input type="checkbox" id="il' + i.id + '"><label for="il' + i.id + '" style="margin:0">' +
        esc(i.emri) + ' <span class="bosh">(' + esc(i.substancaAktive) + ')</span></label> sasia <input type="number" id="sa' + i.id + '" value="10" min="1"></div>';
    }).join('');
  });
}

// kur ndryshon pacienti, fillojme nga e para
$('zgjedhPacientin').onchange = function () {
  s = { vizita: null, receta: null, paralajmerimet: [], vendimet: {} };
  ['rezAlergji', 'rezVizite', 'rezRecete', 'rezVizita2', 'rezHistoriku'].forEach(function (id) { $(id).innerHTML = ''; });
  $('rezDhenie').innerHTML = '<span class="bosh">Fillimisht shkruaj një recetë (hapi 3).</span>';
  ditar('Kartela Klinike', 'u zgjodh pacienti nr. ' + idPacienti(), true);
  hapiAktual = 1;
  zgjidhRolin(roliAktual);
};

$('btnPacient').onclick = function () {
  api('POST', '/api/klinik/pacientet', { numriPersonal: $('pnNumri').value, emri: $('pnEmri').value, mbiemri: $('pnMbiemri').value }).then(function (r) {
    if (r.ok) {
      $('rezBaze').innerHTML = kuti('ok', 'Pacienti ' + esc(r.json.emri + ' ' + r.json.mbiemri) + ' u shtua.');
      ditar('Kartela Klinike', 'u shtua pacienti ' + r.json.emri + ' ' + r.json.mbiemri, true);
      ngarkoPacientet(r.json.id).then(function () { $('zgjedhPacientin').onchange(); });
    } else {
      $('rezBaze').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Kartela Klinike', 'pacienti nuk u shtua: ' + mesazhGabimi(r), false);
    }
  });
};

$('btnIlac').onclick = function () {
  api('POST', '/api/recetat/ilacet', { emri: $('inEmri').value, substancaAktive: $('inSubstanca').value, forma: $('inForma').value }).then(function (r) {
    if (r.ok) {
      $('rezBaze').innerHTML = kuti('ok', 'Ilaçi ' + esc(r.json.emri) + ' u shtua.');
      ditar('Recetat', 'u shtua ilaçi ' + r.json.emri, true);
      ngarkoIlacet();
    } else {
      $('rezBaze').innerHTML = kuti('gabim', esc(mesazhGabimi(r)));
      ditar('Recetat', 'ilaçi nuk u shtua: ' + mesazhGabimi(r), false);
    }
  });
};

ngarkoPacientet();
ngarkoIlacet();

/* rolet */
var pershkrimet = {
  mjeku: 'Ndiq hapat nga 1 deri te 5.',
  barnatorja: 'Jep ilaçin sipas recetës.',
  pacienti: 'Kartela jote, vetëm për lexim.',
  publik: 'Vetëm numra të përgjithshëm.'
};

var roliAktual = 'mjeku';
var hapiAktual = 1;

function zgjidhRolin(roli) {
  roliAktual = roli;
  document.querySelectorAll('#skedat button').forEach(function (b) { b.className = (b.getAttribute('data-roli') === roli) ? 'aktive' : ''; });
  var kartatEMjekut = Array.prototype.slice.call(document.querySelectorAll('.majtas .karta[data-roli="mjeku"]'));
  document.querySelectorAll('.majtas .karta').forEach(function (k) {
    var r = k.getAttribute('data-roli') || 'mjeku';
    var duket;
    if (roli === 'mjeku' && r === 'mjeku') {
      // mjeku e sheh nje hap ne here
      duket = (kartatEMjekut.indexOf(k) + 1 === hapiAktual);
    } else {
      duket = (r === 'te-gjitha' && roli !== 'publik') || r === roli;
    }
    k.style.display = duket ? '' : 'none';
  });
  $('hapat').style.display = (roli === 'mjeku') ? 'flex' : 'none';
  if (roli === 'mjeku' && kartatEMjekut.length) {
    var titulli = kartatEMjekut[hapiAktual - 1].querySelector('h2').textContent.replace(/^\d+\.?/, '');
    $('hapiTitulli').textContent = 'Hapi ' + hapiAktual + ' nga ' + kartatEMjekut.length + ': ' + titulli;
    $('btnMbrapa').disabled = (hapiAktual === 1);
    $('btnTjetra').disabled = (hapiAktual === kartatEMjekut.length);
  }
  $('roliPershkrim').textContent = pershkrimet[roli];
}

$('btnMbrapa').onclick = function () { hapiAktual--; zgjidhRolin('mjeku'); };
$('btnTjetra').onclick = function () { hapiAktual++; zgjidhRolin('mjeku'); };
$('btnRegjistri').onclick = function () { $('paneliRegjistrit').classList.toggle('hapur'); };
document.querySelectorAll('#skedat button').forEach(function (b) {
  b.onclick = function () { zgjidhRolin(b.getAttribute('data-roli')); };
});

$('btnKartela').onclick = function () {
  api('GET', '/api/klinik/pacientet/' + idPacienti() + '/kartela').then(function (r) {
    if (!r.ok) { $('rezKartela').innerHTML = kuti('gabim', esc(mesazhGabimi(r))); return; }
    $('rezKartela').innerHTML = hartoKartelen(r.json);
    ditar('Kartela Klinike', 'pacienti e pa kartelën e vet (vetëm lexim)', true);
  });
};

function numri(vlera, emri) { return '<div class="numri"><b>' + vlera + '</b><span>' + emri + '</span></div>'; }
$('btnStatistika').onclick = function () {
  Promise.all([api('GET', '/api/klinik/statistika'), api('GET', '/api/recetat/statistika')]).then(function (p) {
    if (!p[0].ok || !p[1].ok) { $('rezStatistika').innerHTML = kuti('gabim', 'Statistikat nuk u morën.'); return; }
    var k = p[0].json, r = p[1].json;
    $('rezStatistika').innerHTML = '<h3 style="margin-top:12px">Kartela Klinike</h3><div class="numrat">' +
      numri(k.pacientet, 'pacientë') + numri(k.vizitat, 'vizita') + numri(k.vizitatEMbyllura, 'vizita të mbyllura') + '</div>' +
      '<h3 style="margin-top:12px">Recetat dhe Siguria e Barnave</h3><div class="numrat">' +
      numri(r.recetat, 'receta') + numri(r.paralajmerimeAlergji, 'kujdes për alergji') + numri(r.paralajmerimeNderveprim, 'kujdes për ndërveprim') + '</div>' +
      '<div class="numrat">' + numri(r.vendimeVazhdon, 'mjeku e lejoi') + numri(r.vendimeNdryshon, 'mjeku kërkoi ndryshim') + numri(r.vendimeAnulon, 'mjeku e anuloi') + '</div>';
    ditar('Shëndeti publik', 'u morën statistikat nga të dy modulet (pa të dhëna personale)', true);
  });
};

zgjidhRolin('mjeku');
