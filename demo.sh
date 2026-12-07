#!/bin/bash
# demo e eKartelës. Aplikacioni duhet të jetë i nisur (./gradlew bootRun) dhe i ri (pa të dhëna nga prova e mëparshme)
B=localhost:8080
J='Content-Type: application/json'

p() { python3 -m json.tool 2>/dev/null || cat; }
hap() { echo; echo "=== $1 ==="; read -p "(Enter për ta ekzekutuar)" _; }

hap "1. Moduli Klinik: regjistrojmë alergji te pacienti"
curl -s -X POST $B/api/klinik/pacientet/1/te-dhena -H "$J" \
  -d '{"lloji":"ALERGJI","substanca":"Penicilina","ashpersia":"e larte","reaksioni":"skuqje","statusi":"aktive"}'
echo "U regjistrua."

hap "2. Moduli Klinik: regjistrojmë një vizitë"
curl -s -X POST $B/api/klinik/vizitat -H "$J" \
  -d '{"idPacienti":1,"idMjeku":1,"idInstitucioni":1,"arsyeja":"kontroll"}' | p

hap "3. Moduli Recetat: kontrollojmë recetën me Amoksicilin (paralajmërim për alergji nga moduli Klinik)"
curl -s -X POST $B/api/recetat/kontrollo -H "$J" \
  -d '{"idPacienti":1,"idMjeku":1,"idVizite":1,"rreshtat":[{"idIlaci":1,"doza":"1x3","sasia":10}]}' | p

hap "4. Barnatorja provon të japë ilaçin pa vendimin e mjekut (duhet të refuzohet)"
curl -s -X POST $B/api/recetat/dhenie -H "$J" \
  -d '{"idRreshti":1,"idBarnatore":1,"sasia":5,"dataOra":"2026-12-08T10:00:00"}' | p

hap "5. Mjeku vendos VAZHDON me arsye"
curl -s -X POST $B/api/recetat/paralajmerimet/1/vendim -H "$J" \
  -d '{"vendimi":"VAZHDON","arsyeja":"benefiti eshte me i madh"}' | p

hap "6. Barnatorja jep 5 nga 10 (E_DHENE_PJESERISHT)"
curl -s -X POST $B/api/recetat/dhenie -H "$J" \
  -d '{"idRreshti":1,"idBarnatore":1,"sasia":5,"dataOra":"2026-12-08T10:00:00"}' | p

hap "7. Historiku i pacientit (moduli Klinik merr përmbledhjet nga moduli Recetat)"
curl -s "$B/api/klinik/pacientet/1/historiku?idMjeku=1&arsyeja=demo" | p
