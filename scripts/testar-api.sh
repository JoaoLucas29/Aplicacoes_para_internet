BASE="${1:-http://localhost:8081}"
U="teste_$(date +%s)"; S="senha123"; FALHAS=0

checa() {
  if [ "$2" = "$3" ]; then echo "OK    $1 ($3)"; else echo "FALHA $1 (esperado $2, obtido $3)"; FALHAS=$((FALHAS+1)); fi
}
status() { curl -s -o /tmp/resp.json -w '%{http_code}' "$@"; }
J='Content-Type: application/json'

checa "health"                         200 "$(status "$BASE/api/health")"
checa "cadastro"                       201 "$(status -X POST "$BASE/api/usuarios" -H "$J" -d "{\"nome\":\"$U\",\"senha\":\"$S\"}")"
checa "login"                          200 "$(status -X POST "$BASE/api/login" -H "$J" -d "{\"nome\":\"$U\",\"senha\":\"$S\"}")"
TOKEN=$(sed -n 's/.*"token": *"\([^"]*\)".*/\1/p' /tmp/resp.json)
echo "      JWT com $(echo "$TOKEN" | tr '.' '\n' | wc -l) partes"
checa "perfil sem token"               401 "$(status "$BASE/api/usuarios/me")"
checa "perfil com JWT"                 200 "$(status "$BASE/api/usuarios/me" -H "Authorization: Bearer $TOKEN")"
checa "JWT adulterado"                 401 "$(status "$BASE/api/usuarios/me" -H "Authorization: Bearer ${TOKEN%.*}.assinaturafalsa")"
checa "criar ideia"                    201 "$(status -X POST "$BASE/api/ideias" -H "$J" -H "Authorization: Bearer $TOKEN" -d '{"titulo":"Teste","descricao":"via cURL"}')"
ID=$(sed -n 's/.*"id": *\([0-9]*\),.*/\1/p' /tmp/resp.json | head -1)
checa "listar ideias"                  200 "$(status "$BASE/api/ideias")"
checa "votar"                          201 "$(status -X POST "$BASE/api/ideias/$ID/votos" -H "Authorization: Bearer $TOKEN")"
checa "votar de novo"                  409 "$(status -X POST "$BASE/api/ideias/$ID/votos" -H "Authorization: Bearer $TOKEN")"
checa "comentar"                       201 "$(status -X POST "$BASE/api/ideias/$ID/comentarios" -H "$J" -H "Authorization: Bearer $TOKEN" -d '{"texto":"ok"}')"
checa "atualizar só a senha (parcial)" 200 "$(status -X PUT "$BASE/api/usuarios/me" -H "$J" -H "Authorization: Bearer $TOKEN" -d '{"senha":"outraSenha1"}')"
checa "excluir ideia"                  204 "$(status -X DELETE "$BASE/api/ideias/$ID" -H "Authorization: Bearer $TOKEN")"
checa "logout"                         204 "$(status -X POST "$BASE/api/logout" -H "Authorization: Bearer $TOKEN")"
checa "JWT revogado"                   401 "$(status "$BASE/api/usuarios/me" -H "Authorization: Bearer $TOKEN")"

echo; [ $FALHAS -eq 0 ] && echo "Tudo certo." || { echo "$FALHAS verificação(ões) falharam."; exit 1; }
