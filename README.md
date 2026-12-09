# Rabbit Hell Survivor

![Rabbit Hell Survivor](assets/ui/menu.png)

Un *survivor-like* en pixel art : une carotte et ses prédateurs apprivoisés tiennent tête à des hordes de lapins sanguinaires.

Développé en Java 21 avec [libGDX](https://libgdx.com/) par le studio **15yearsbetween**.

## Le jeu

Tu incarnes une carotte perdue sur une carte de 8192 × 8192 px, envahie par des lapins corrompus. Tes compagnons attaquent automatiquement. Toi, tu te déplaces, tu ramasses l'expérience et tu fais les bons choix à chaque niveau.

- **12 lignées de compagnons**, 3 par élément. Elles peuvent évoluer aux niveaux 4 et 8, jusqu'au niveau 10. Le jeu te demande chaque fois si tu veux faire évoluer ton prédateur : si tu refuses, il garde sa forme pour toujours mais continue de gagner des niveaux. Tu choisis ton starter parmi 4 d'entre elles (une par élément).
- **Capture** : à chaque partie, un compagnon sauvage tiré au sort t'attend dans le coin de la carte de chaque élément. L'équipe compte au maximum 4 compagnons.
- **Fusions** : deux compagnons d'éléments différents arrivés au niveau 10 peuvent fusionner une fois. Ils débloquent une attaque spéciale permanente : Orage ascendant, Tsunami électrique, Éruption de vapeur, Nénuphar engloutissant, Ronces infernales ou Anneau foudroyant.
- **Combos** : deux prédateurs du **même** élément arrivés au niveau 10 peuvent s'unir, avec la même règle que les fusions (une seule fois par compagnon). Ils débloquent une attaque permanente :
  - Feu, **Barbecue volcanique** : une pluie de braises laisse des flaques de lave.
  - Eau, **Déluge** : une pluie battante autour de toi ralentit fortement les lapins.
  - Plante, **Piège de la jungle** : des racines immobilisent les lapins, puis le lynx bondit sur chacun.
  - Électrik, **Surcharge** : les lapins touchés se chargent et explosent en chaîne sur leurs voisins.
- **Montée de niveau** : à chaque niveau, tu choisis une carte parmi 4 (fusion, niveau d'un compagnon, bonus passif).

### L'équipe de prédateurs

![Les 4 lignées de départ](docs/equipe.png)

![Les 8 autres lignées](docs/nouveaux.png)

| Élément | Stade 1 | Stade 2 | Stade 3 |
|---|---|---|---|
| Feu | **Tisonnet** (starter) | Fournaille | Hautfourneau |
| Feu | Grillot | Barbecroc | Rôtissoire |
| Feu | Cendrelle | Magmaboa | Volcanaconda |
| Plante | **Croquepousse** (starter) | Mâchronce | Dévorarbre |
| Plante | Mousselin | Lichelynx | Sylvalynx |
| Plante | Tondinet | Débroussor | Moissonator |
| Eau | **Crocabulle** (starter) | Scaphacroc | Croquamiral |
| Eau | Ruissot | Torrenvison | Cascavison |
| Eau | Spinette | Spinoflot | Spinomarée |
| Électrik | **Volfaucon** (starter) | Tonnerduc | Archiduc |
| Électrik | Bobinou | Teslabot | Teslarque |
| Électrik | Voltinet | Renardynamo | Foudrenard |

Chaque espèce a sa propre attaque, et chaque lignée garde une identité :

| Lignée | Identité | Attaques (stade 1 → 3) |
|---|---|---|
| Tisonnet | forge | Coup de tison (mêlée) → Bombe de scories (projectile) → Souffle de forge (rayon) |
| Grillot | barbecue | Charbons tournants (orbitale) → Gril brûlant (zone au sol) → Fournaise (aura) |
| Cendrelle | lave | Morsure de cendre (mêlée, brûlure) → Crachat de lave (projectile + flaque) → Coulée de lave (traînée) |
| Crocabulle | marine | Crachat de bulles (projectile) → Torpille d'eau (tête chercheuse) → Bordée (éventail) |
| Ruissot | torrent | Morsure du vison (mêlée rapide) → Courant vif (fouet) → Cascade (vague, recul) |
| Spinette | marée | Dard de bulles (ralentit) → Sillage (zone qui ralentit) → Raz-de-marée (onde de choc, recul) |
| Croquepousse | racines | Racine fouet (fouet) → Semis tranchant (boomerang) → Rayon chlorophylle (rayon) |
| Mousselin | chasse | Griffe moussue (mêlée) → Feuilles rasoirs (éventail) → Bond sylvestre (grosse mêlée, recul) |
| Tondinet | jardin | Brins tranchants (orbitale) → Fil débroussailleur (aura) → Récolte (zone qui soigne) |
| Volfaucon | ciel | Plume foudre (éclair en chaîne) → Orbe d'orage (projectile) → Foudre céleste (frappes aléatoires) |
| Bobinou | machine | Étincelle (projectile) → Cage de Tesla (zone, étourdit) → Tempête Tesla (rayon) |
| Voltinet | statique | Crocs statiques (mêlée, étourdit) → Queue dynamo (orbitale) → Foudre fauve (onde de choc, étourdit) |

Effets possibles : **brûlure** (dégâts dans le temps), **ralentissement**, **étourdissement** et **recul**. Un lapin touché prend la couleur de son effet. Les boss résistent au ralentissement et ne subissent ni étourdissement ni recul.

#### Mots-clés des attaques

Chaque attaque porte des mots-clés, qui serviront aux futurs bonus passifs (par exemple « +20 % de dégâts aux attaques *Feu* ») :

| Catégorie | Mots-clés | Règle |
|---|---|---|
| Élément | Feu, Eau, Plante, Électrik, Neutre | Écrit à la main sur chaque attaque (Neutre pour les attaques physiques). Deux éléments pour les fusions. |
| Portée | Corps à corps, Distance, Autour de soi | Déduite du comportement. |
| Forme | Projectile, Rayon, Zone, Aura, Orbitale, Onde | Déduite du comportement. Les frappes du ciel comptent comme Orbitale, les chaînes comme Rayon. |
| Rythme | Continu, Lourd, Rapide | Continu si l'attaque blesse par intervalles ; sinon Lourd à partir de 80 dégâts ou 2,2 s de recharge ; sinon Rapide jusqu'à 1,3 s de recharge. |
| Effet | Brûlure, Ralentissement, Étourdissement, Recul, Soin | Déduit des effets de l'attaque. |

Dans le code : `Attack.getKeywords()` et `Attack.hasKeyword(...)`, enum `Keyword` (les seuils y sont regroupés).

#### Ajouter une attaque

Les attaques à comportement (orbitale, aura, zone au sol, projectile, fouet, frappes aléatoires, onde de choc, vague) sont dans `Entity/combat/skill/`. Pour en créer une nouvelle :

1. ajouter une ligne dans l'enum `Skill` : un comportement existant + ses chiffres (`SkillSpec`), sans oublier son élément (`.element(Keyword.FEU)`) ;
2. la donner à une espèce dans `CompanionAttack`.

Pour un mouvement vraiment nouveau, écrire une classe qui implémente `SkillBehavior` (elle dit aussi sa portée, sa forme et si elle blesse en continu).

### Les lapins

![Les lapins sanguinaires](docs/lapins.png)

| Apparition | Ennemi |
|---|---|
| 0:00 | Lapereau |
| 1:00 | Lapin à crocs |
| 5:00 | **Boss** : Comte Lapinou |
| 6:00 | Lièvre enragé |
| 10:00 | **Boss** : Lapin cuirassé |
| 11:00 | Lapin-tonneau |
| 15:00 | **Boss final** : la Reine des Garennes |

Les lapins apparaissent de plus en plus vite au fil de la partie.

### Contrôles

| Action | Touche |
|---|---|
| Se déplacer | **Z Q S D** (AZERTY) / **W A S D** (QWERTY), ou les flèches |
| Valider | Entrée |
| Pause | Échap |
| Afficher les hitbox | F3 |

> Les touches sont lues selon leur **position** sur le clavier : le même groupe de quatre touches fonctionne quelle que soit la disposition (ZQSD en AZERTY, WASD en QWERTY).

## Environnement de développement

Environnement de développement avec Java 21 et Docker. Le jeu est dans `core`, son lanceur desktop dans `lwjgl3`.

### Prérequis

- **Windows 11 :** VS Code, Docker Desktop et Ubuntu sous WSL 2 avec WSLg. Activer Ubuntu dans Docker Desktop → Settings → Resources → WSL Integration.
- **Linux Mint :** VS Code (commande `code` disponible), Docker Engine avec Compose actif et accessible sans `sudo`, et `xauth` (`sudo apt install xauth`). Une session graphique X11/XWayland et PulseAudio ou pipewire-pulse sont nécessaires.

### Démarrer

- **Windows :** double-cliquer sur `DEMARRER.exe`.
- **Mint :** exécuter `./DEMARRER.sh`. Si nécessaire, rendre le script exécutable avec `chmod +x DEMARRER.sh`.

Les lanceurs préparent le conteneur, installent l’extension Dev Containers et ouvrent VS Code dans `/workspace`. Accepter la confiance du dossier si elle est demandée. Internet est nécessaire au premier lancement.

### Compiler et lancer le jeu

Dans le terminal VS Code du conteneur :

```bash
./gradlew build
./gradlew lwjgl3:run
```

Dans VS Code : **Ctrl+Maj+B** pour compiler, ou **F1 → Tasks: Run Task → Jeu : lancer**. Installer le pack Java de Microsoft si proposé.

> Le premier build est long : Gradle télécharge ses dépendances et empaquette toutes les images. Pendant `lwjgl3:run`, la barre de progression reste bloquée tant que la fenêtre du jeu est ouverte : c'est normal.

### Git / SSH

VS Code transmet l’agent SSH du PC au conteneur. **Les clés privées restent sur le PC : ne pas les copier dans le dépôt ou l’image.** Chaque membre charge sa propre clé.

Effectuer la configuration suivante **sur le PC**, avant de lancer le conteneur.

#### Windows

Dans PowerShell en administrateur, une seule fois :

```powershell
Set-Service ssh-agent -StartupType Automatic
Start-Service ssh-agent
```

Dans PowerShell normal :

```powershell
ssh-add
ssh-add -l
```

Utiliser OpenSSH Windows. Si le service est absent, installer la fonctionnalité « Client OpenSSH ». Pour une clé avec un nom personnalisé, fournir son chemin à `ssh-add`.

#### Linux Mint

Avec l’agent de la session graphique :

```bash
ssh-add
./DEMARRER.sh
```

Si aucun agent n’est actif, exécuter d’abord `eval "$(ssh-agent -s)"`. Pour une clé personnalisée, utiliser `ssh-add ~/.ssh/ma_cle`.

#### Vérifier l’accès

Après avoir chargé la clé, fermer complètement VS Code puis relancer le lanceur depuis la session qui possède l’agent. Dans le terminal VS Code du conteneur :

```bash
ssh-add -l
git ls-remote origin HEAD
```

Si aucune clé n’apparaît, refaire `ssh-add` sur le PC. En cas de `Permission denied (publickey)`, vérifier la clé, les droits du compte et l’adresse du dépôt (`git remote -v`). Au premier accès, vérifier l’empreinte du serveur auprès de l’hébergeur avant de l’accepter.

## Crédits

- **Studio :** 15yearsbetween
- **Développement :** Aaron, Alexis et Victor. Le jeu est né d'un projet étudiant réalisé en 3 semaines à Epitech Nancy (novembre 2026).
- **Moteur :** [libGDX](https://libgdx.com/) (licence Apache 2.0)
- **Police :** Press Start 2P, sous SIL Open Font License 1.1 (voir `assets/fonts/OFL.txt`)

## Licence

Copyright (c) 2026 15yearsbetween and contributors.

Rabbit Hell Survivor (code source et graphismes originaux) est distribué sous la licence **[PolyForm Noncommercial 1.0.0](https://polyformproject.org/licenses/noncommercial/1.0.0)**. Voir le fichier [`LICENSE`](LICENSE).

- ✅ Tu peux y jouer, étudier le code, le modifier et le partager pour un usage personnel, amateur, éducatif ou associatif.
- ❌ La vente, ou l'utilisation dans un produit ou service payant, demande une autorisation écrite de 15yearsbetween.

Les fichiers tiers gardent leur propre licence (voir les crédits ci-dessus).
