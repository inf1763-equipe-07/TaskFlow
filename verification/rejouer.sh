#!/usr/bin/env bash
# rejoue les scénarios de verification/ et compare leurs sorties aux références de la v1.0.0.
set -u
shopt -s nullglob

racine=$(cd "$(dirname "$0")/.." && pwd)
verif="$racine/verification"

usage() {
  echo "Usage : verification/rejouer.sh [--jar FICHIER.jar | --classes DOSSIER]" >&2
  exit 2
}

chemin_java() {
  local absolu
  absolu="$(cd "$(dirname "$1")" && pwd)/$(basename "$1")"
  if command -v cygpath > /dev/null; then cygpath -w "$absolu"; else echo "$absolu"; fi
}

libelle() {
  case $1 in
    txt) echo "stdout" ;;
    err) echo "stderr" ;;
    code) echo "code de sortie" ;;
    donnees) echo "fichier de données" ;;
  esac
}

lancement=()
case ${1-} in
  --jar) [ $# -eq 2 ] && [ -f "$2" ] || usage; lancement=(-jar "$(chemin_java "$2")") ;;
  --classes) [ $# -eq 2 ] && [ -d "$2" ] || usage; lancement=(-cp "$(chemin_java "$2")" taskflow.Main) ;;
  '') ;;
  *) usage ;;
esac

scenarios=("$verif"/scenarios/*.txt)
if [ ${#scenarios[@]} -eq 0 ]; then
  echo "Aucun scénario dans $verif/scenarios." >&2
  exit 2
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

if [ ${#lancement[@]} -eq 0 ]; then
  sources="$racine/src"
  [ -d "$racine/src/main/java" ] && sources="$racine/src/main/java"
  find "$sources" -name '*.java' -print0 | xargs -0 javac --release 21 -encoding UTF-8 -d "$tmp/classes" || {
    echo "Échec de la compilation de $sources avec Java 21." >&2
    exit 2
  }
  lancement=(-cp "$(chemin_java "$tmp/classes")" taskflow.Main)
fi

echo "Java : $(java -version 2>&1 | head -n 1)"
echo "Lancement : java ${lancement[*]}"
echo

ok=0
ko=0
ignores=0
for scenario in "${scenarios[@]}"; do
  nom=$(basename "$scenario" .txt)
  dossier="$tmp/$nom"
  travail="$dossier/travail"
  mkdir -p "$travail"

  fichier=Sauvegarde.txt
  arguments=()
  if [ -f "$verif/scenarios/$nom.args" ]; then
    fichier=$(head -n 1 "$verif/scenarios/$nom.args" | tr -d '\r')
    arguments=("$fichier")
  fi
  if [ -f "$verif/donnees/$nom.txt" ]; then
    mkdir -p "$(dirname "$travail/$fichier")"
    tr -d '\r' < "$verif/donnees/$nom.txt" > "$travail/$fichier"
  fi
  tr -d '\r' < "$scenario" > "$dossier/entree.txt"

  if [ -f "$verif/scenarios/$nom.illisible" ]; then
    chmod 000 "$travail/$fichier"
    if [ -r "$travail/$fichier" ]; then
      echo "IGNORÉ  $nom (chmod 000 n'empêche pas la lecture sur ce système)"
      ignores=$((ignores + 1))
      continue
    fi
  fi

  (cd "$travail" && java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 "${lancement[@]}" ${arguments[@]+"${arguments[@]}"} \
    < "$dossier/entree.txt" > "$dossier/obtenu.txt" 2> "$dossier/obtenu.err")
  echo $? > "$dossier/obtenu.code"
  [ -f "$verif/scenarios/$nom.illisible" ] && chmod u+r "$travail/$fichier"
  [ -f "$travail/$fichier" ] && cp "$travail/$fichier" "$dossier/obtenu.donnees"

  ecarts=()
  for partie in txt err code donnees; do
    reference="$verif/references/$nom.$partie"
    obtenu="$dossier/obtenu.$partie"
    if [ -f "$reference" ] && [ -f "$obtenu" ]; then
      diff --strip-trailing-cr "$reference" "$obtenu" > "$dossier/diff.$partie" && continue
    elif [ ! -f "$reference" ] && [ ! -f "$obtenu" ]; then
      continue
    elif [ -f "$reference" ]; then
      echo "fichier attendu, absent à la fin du scénario" > "$dossier/diff.$partie"
    else
      echo "fichier produit par le scénario, sans référence" > "$dossier/diff.$partie"
    fi
    ecarts+=("$partie")
  done

  if [ ${#ecarts[@]} -eq 0 ]; then
    echo "OK      $nom"
    ok=$((ok + 1))
  else
    echo "KO      $nom"
    for partie in "${ecarts[@]}"; do
      echo "  -- $(libelle "$partie") (< référence, > obtenu)"
      sed 's/^/     /' "$dossier/diff.$partie"
    done
    ko=$((ko + 1))
  fi
done

echo
echo "Bilan : $ok OK, $ko KO, $ignores ignoré(s) sur ${#scenarios[@]} scénario(s)."
[ "$ko" -eq 0 ]
