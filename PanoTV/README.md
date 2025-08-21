## PanoTV — Application Android de streaming TV (Kodular / Niotron / MIT App Inventor)

PanoTV est une application de streaming mobile moderne permettant de regarder des chaînes TV en direct (HLS/M3U8), avec un design soigné et une expérience utilisateur fluide (inspirée de Yacine TV, en mieux).

Cette boîte à outils fournit:

- Assets de marque: logo SVG et fond dégradé pour l’écran d’accueil (splash)
- Thème et couleurs (sombre par défaut)
- Chaînes et catégories dynamiques via un fichier JSON hébergé
- Chaînes d’exemple avec flux HLS de démonstration
- Textes d’interface en français
- Guide d’assemblage détaillé pour Kodular/Niotron/MAI

---

### 1) Design & Thème

- Couleurs (voir `ui/colors.json`):
  - primary: `#1E1E2F` (fond sombre)
  - accent: `#FF6F3C` (boutons, surbrillances)
  - onPrimary/onSurface: `#FFFFFF` (texte sur fond sombre)
  - surface: `#23233A`, card: `#2A2A44`, divider: `#3A3A5A`
- Typographies (voir `ui/typography.md`):
  - Titres: Poppins Bold 20–24pt
  - Texte/Labels: Roboto Medium 14–16pt
  - Infos/Secondaire: Roboto Regular 12pt
- Assets:
  - Logo: `assets/logo.svg`
  - Splash: `assets/splash_gradient.svg` (dégradé Dark Blue → Black)

Recommandations UX:

- Transitions douces entre écrans (Fade, Slide)
- Animations discrètes au toucher (scale-in/scale-out)
- Indicateurs de chargement modernes pendant la mise en mémoire tampon
- Popups d’erreur minimales et claires
- Pull-to-refresh pour listes
- Grilles réactives adaptées aux écrans divers

---

### 2) Données dynamiques (JSON en ligne)

- Fichier d’exemple: `feeds/panotv.json`
- Schéma simple:

```json
{
  "meta": {"version": 1, "updatedAt": "2025-01-01T00:00:00Z", "lang": "fr"},
  "categories": [
    {
      "id": "sports",
      "name": "Sports",
      "channels": [
        {
          "id": "demo-sport-1",
          "name": "Sport Demo 1",
          "description": "Chaîne de sport (démo)",
          "logo": "https://your.cdn.example/logos/sport1.png",
          "stream": "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
          "tags": ["HD", "HLS"]
        }
      ]
    }
  ]
}
```

Hébergement recommandé (gratuit):

- GitHub Pages (branche `gh-pages`) — placez `panotv.json` et accédez via `https://<user>.github.io/<repo>/panotv.json`
- GitHub Gist (Public) — raw URL direct
- JSONBin / Firebase Hosting / Netlify — n’importe quel HTTPS public

Astuce: activez le cache côté CDN à 1–5 min pour équilibrer réactivité et charge.

---

### 3) Assemblage dans Kodular (équivalent dans Niotron/MAI)

Screens recommandés:

1. Screen1 (Splash)
2. Home (Catégories + Recherche)
3. Channels (Liste par catégorie)
4. Player (ExoPlayer plein écran)
5. Favorites (Favoris)
6. Settings (Paramètres/About)

Composants clés (Kodular):

- Layouts: Vertical/Horizontal/Scroll/Arrangement + CardView pour cartes
- List/Grids: Dynamic Components (extension) OU ListView/ImageList + arrangements custom en grille
- Réseau: Web (GET), JSON Utilities pour parsing
- Multimédia: ExoPlayer (lecture HLS), Notifier
- Stockage: TinyDB (favoris, thème)
- UI: Image, Label, Button/IconButton, Spinner, Switch, Circular_Progress
- Effets: Animation Utilities (tap scale), Clock (splash timing), SwipeRefresh (pull-to-refresh)

Navigation conseillée:

- Barre d’app en haut: logo + icône de recherche
- Onglets/Bottom bar: Accueil, Favoris, Paramètres

Flux logique (blocs, résumé):

- Screen1.Initialize:
  - Afficher `assets/splash_gradient.svg` + logo centré
  - Lancer Clock (1.2–1.8s) → ouvrir `Home`

- Home.Initialize:
  - Appeler Web.Get sur URL JSON
  - Web.GotText → parser JSON → sauvegarder `global categories`
  - Construire dynamiquement les puces de catégories (HorizontalScroll)
  - Charger un aperçu de chaînes (grille) pour la catégorie sélectionnée
  - Recherche: filtrer `channels` par `name`/`description` (insensible à la casse)
  - Pull-to-refresh: relancer Web.Get

- Channels (si écran séparé):
  - Paramètre d’entrée: `categoryId`
  - Construire grille: carte = logo + nom + cœur (favori)
  - Tap carte → ouvrir `Player` avec `channel` sérialisé (JSON ou dictionnaire)
  - Tap cœur → toggle favori (TinyDB tag `favorites` = liste d’IDs)

- Player.Initialize:
  - Afficher titre + fond flouté (utiliser logo en arrière-plan flou → image + transparence)
  - ExoPlayer.Source = channel.stream, ExoPlayer.Start
  - Montrer CircularProgress pendant BufferingStarted; cacher sur BufferingEnded
  - Boutons: Play/Pause, Retour, Plein écran (Orientation Sensor/Screen.FullScreen)
  - Gestion erreurs: `PlayerError` → Notifier.ShowAlert(strings_fr.error_stream)

- Favorites:
  - Lire TinyDB `favorites`
  - Construire une grille filtrée des `global channels` correspondant aux IDs
  - Swipe pour supprimer (si extension Swipe dispo) sinon long-press → confirmer → retirer et mettre à jour TinyDB
  - État vide: `"No favorites yet"` en FR: "Aucun favori"

- Settings:
  - Switch "Mode sombre" (par défaut activé). Sauver dans TinyDB `theme=dark|light`
  - Bouton "À propos" (version, développeur)
  - Bouton "Feedback" → `ActivityStarter` email intent

Clés TinyDB suggérées:

- `favorites` → liste d’`channel.id`
- `theme` → `"dark" | "light"`

Performances:

- Précharger/mettre en cache les logos (WebViewer.Cache ou Image cache si dispo)
- Utiliser des arrangements recyclés avec Dynamic Components pour grandes listes
- Limiter la profondeur des layouts imbriqués

---

### 4) Textes FR et i18n

Tous les textes d’interface sont fournis dans `ui/strings_fr.json`. Importez-les comme constantes ou mappez-les dans TinyDB/variables globales au démarrage.

Clés principales: `nav_home`, `nav_favorites`, `nav_settings`, `pull_to_refresh`, `player_fullscreen`, `buffering`, etc.

---

### 5) Styles visuels

- Utilisez `#1E1E2F` pour les fonds d’écran et `#2A2A44` pour les cartes
- Couleur d’accent `#FF6F3C` pour boutons actifs, cœurs, surlignage
- Coins 12–16dp pour cartes, ombres douces
- États pressés: légère réduction d’échelle (0.96) + teinte

---

### 6) Hébergement et mises à jour des chaînes

1. Copiez `feeds/panotv.json` dans un dépôt public
2. Activez GitHub Pages (ou Gist public) pour obtenir une URL HTTPS
3. Dans l’app, configurez l’URL du Web.Get vers cette URL
4. Pour mettre à jour les chaînes, modifiez le JSON côté serveur — l’app affichera les nouveaux éléments au prochain rafraîchissement

> Conseil: conservez des `id` stables pour les chaînes afin de préserver les favoris.

---

### 7) Test rapide en local (démo des flux)

Les flux inclus sont des flux HLS de démonstration (Sintel/MUX). Remplacez par vos liens M3U8 légitimes.

---

### 8) Checklist des écrans (à reproduire dans l’éditeur)

- Splash: Image(logo) centrée, fond `assets/splash_gradient.svg`, Clock → Home
- Home: AppBar (logo + search), HorizontalScroll chips catégories, grille de chaînes, SwipeRefresh, Web+JSON parse
- Player: ExoPlayer, contrôles (Play/Pause/Back/Fullscreen), fond flouté du logo
- Favorites: Grille filtrée, swipe/long-press pour retirer, état vide
- Settings: Switch Dark Mode, About, Feedback (email intent)

---

### 9) Licence assets

Le logo et le dégradé fournis peuvent être utilisés dans PanoTV. Pour logos de chaînes réelles, utilisez uniquement des ressources dont vous possédez les droits.

---

### 10) Versions/Infos

- Nom du projet: PanoTV
- Langue interface: Français
- Plateformes: Kodular, Niotron, MIT App Inventor (avec équivalences)

