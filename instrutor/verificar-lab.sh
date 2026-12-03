#!/usr/bin/env bash
# Verifica se a máquina está pronta para o minicurso. Rode da raiz do repositório.
set -u
ok=0
check() { # nome, comando, padrão esperado
  local saida
  saida=$(eval "$2" 2>&1 | head -3)
  if echo "$saida" | grep -Eq "$3"; then
    printf '  [ok]    %s\n' "$1"
  else
    printf '  [FALHA] %s\n          saída: %s\n' "$1" "$(echo "$saida" | head -1)"
    ok=1
  fi
}

echo "Ferramentas:"
check "Java 21+"            "java -version"                 'version "(2[1-9]|[3-9][0-9])'
check "git"                 "git --version"                 'git version'
check "OpenCode >= 1.18"    "opencode --version"            '^1\.(1[89]|[2-9][0-9])\.'
echo "Rede:"
check "GitHub"              "curl -sI https://github.com"                    'HTTP/'
check "Maven Central"       "curl -sI https://repo.maven.apache.org/maven2/" 'HTTP/'
check "OpenCode"            "curl -sI https://opencode.ai"                   'HTTP/'
echo "Projeto:"
check "./mvnw verify"       "./mvnw -q -B verify >/dev/null 2>&1 && echo PASSOU" 'PASSOU'
check "config do OpenCode"  "opencode debug config"         '"permission"'

if [ $ok -eq 0 ]; then echo "Máquina pronta."; else echo "Há itens com falha."; fi
exit $ok
