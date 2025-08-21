# PanoTV - Application de Streaming TV en Direct

PanoTV est une application Android moderne et professionnelle pour regarder des chaînes de télévision en direct. L'application offre une expérience utilisateur exceptionnelle avec un design moderne et des fonctionnalités avancées.

## 🎯 Fonctionnalités Principales

### 📱 Interface Utilisateur
- **Design moderne** avec thème sombre par défaut
- **Navigation fluide** avec ViewPager2 et BottomNavigationView
- **Animations fluides** pour les transitions et interactions
- **Interface responsive** adaptée à différentes tailles d'écran

### 📺 Streaming Vidéo
- **Lecteur vidéo intégré** utilisant ExoPlayer
- **Support HLS/M3U8** pour les flux de streaming
- **Mode plein écran** avec contrôles optimisés
- **Gestion des erreurs** et reconnexion automatique

### 🏠 Écran d'Accueil
- **Recherche de chaînes** en temps réel
- **Catégories horizontales** (Sports, Actualités, Films, etc.)
- **Grille de chaînes** avec logos et informations
- **Pull-to-refresh** pour actualiser les données

### ⭐ Favoris
- **Gestion des favoris** avec stockage local
- **Interface dédiée** pour les chaînes favorites
- **Swipe-to-remove** pour supprimer des favoris
- **État vide** avec message informatif

### ⚙️ Paramètres
- **Mode sombre/clair** configurable
- **Informations sur l'application**
- **Formulaire de feedback**
- **Version et développeur**

## 🎨 Design & UX

### Palette de Couleurs
- **Primaire** : Bleu foncé (#1E1E2F) - Arrière-plan
- **Secondaire** : Blanc (#FFFFFF) - Texte et cartes
- **Accent** : Orange (#FF6F3C) - Boutons et surbrillances

### Typographie
- **Titres** : Poppins Bold, 20-24pt
- **Texte/Labels** : Roboto Medium, 14-16pt
- **Petites infos** : Roboto Regular, 12pt

### Composants UI
- **Cartes Material Design** avec ombres et coins arrondis
- **Boutons animés** avec effets de ripple
- **Indicateurs de chargement** personnalisés
- **États vides** avec illustrations

## 🏗️ Architecture Technique

### Architecture MVVM
- **ViewModel** pour la logique métier
- **LiveData** pour la réactivité
- **Repository Pattern** pour la gestion des données
- **Coroutines** pour les opérations asynchrones

### Base de Données
- **Room Database** pour le stockage local
- **DAO** pour les opérations CRUD
- **Type Converters** pour les types complexes
- **Migrations** pour les mises à jour

### Réseau
- **Retrofit** pour les appels API
- **OkHttp** avec intercepteurs
- **Gson** pour la sérialisation JSON
- **Gestion d'erreurs** robuste

### Lecteur Vidéo
- **ExoPlayer** pour le streaming
- **HLS MediaSource** pour les flux HLS
- **Contrôles personnalisés** avec overlay
- **Gestion du cycle de vie** optimisée

## 📁 Structure du Projet

```
app/src/main/java/com/panotv/app/
├── data/
│   ├── api/           # Services API et configuration réseau
│   ├── database/      # Room Database et DAOs
│   ├── model/         # Modèles de données
│   └── repository/    # Repository pattern
├── ui/
│   ├── adapters/      # RecyclerView adapters
│   ├── favorites/     # Écran des favoris
│   ├── home/          # Écran d'accueil
│   ├── main/          # Activité principale
│   ├── player/        # Lecteur vidéo
│   ├── settings/      # Paramètres
│   └── splash/        # Écran de démarrage
└── service/           # Services en arrière-plan
```

## 🚀 Installation et Configuration

### Prérequis
- Android Studio Arctic Fox ou plus récent
- Android SDK 24+ (API Level 24)
- Kotlin 1.9.10+
- Gradle 8.2.0+

### Configuration
1. **Cloner le repository**
   ```bash
   git clone https://github.com/your-username/panotv.git
   cd panotv
   ```

2. **Configurer l'API**
   - Modifier `NetworkModule.kt` avec votre URL API
   - Configurer les endpoints dans `ApiService.kt`

3. **Ajouter les icônes**
   - Placer les icônes dans `res/drawable/`
   - Référencer dans les layouts

4. **Compiler et exécuter**
   ```bash
   ./gradlew assembleDebug
   ```

### Configuration API
L'application attend une API JSON avec la structure suivante :

```json
{
  "success": true,
  "data": {
    "categories": [
      {
        "id": "sports",
        "name": "sports",
        "display_name": "Sports",
        "color": "#FF6F3C"
      }
    ],
    "channels": [
      {
        "id": "tf1",
        "name": "TF1",
        "logo": "https://example.com/tf1.png",
        "stream_url": "https://example.com/tf1.m3u8",
        "category": "entertainment",
        "is_hd": true
      }
    ]
  }
}
```

## 📱 Captures d'Écran

### Écrans Principaux
- **Splash Screen** : Logo animé avec gradient
- **Accueil** : Catégories et grille de chaînes
- **Lecteur** : Vidéo plein écran avec contrôles
- **Favoris** : Liste des chaînes favorites
- **Paramètres** : Configuration de l'application

## 🔧 Personnalisation

### Thèmes et Couleurs
- Modifier `colors.xml` pour changer la palette
- Ajuster `themes.xml` pour les styles
- Personnaliser les composants dans `styles.xml`

### Fonctionnalités
- Ajouter de nouvelles catégories dans `HomeViewModel`
- Étendre les modèles de données selon vos besoins
- Implémenter de nouvelles fonctionnalités dans les ViewModels

### API
- Adapter `ApiService.kt` à votre structure de données
- Modifier les modèles dans `data/model/`
- Configurer la gestion d'erreurs

## 🐛 Dépannage

### Problèmes Courants
1. **Erreur de compilation** : Vérifier les versions des dépendances
2. **Lecteur ne fonctionne pas** : Vérifier les URLs de streaming
3. **API ne répond pas** : Vérifier la configuration réseau
4. **Crash au démarrage** : Vérifier les permissions dans le manifeste

### Logs et Debug
- Utiliser `Log.d()` pour le débogage
- Vérifier les logs réseau dans `NetworkModule`
- Tester les endpoints API séparément

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

## 🤝 Contribution

Les contributions sont les bienvenues ! Veuillez :
1. Fork le projet
2. Créer une branche pour votre fonctionnalité
3. Commiter vos changements
4. Pousser vers la branche
5. Ouvrir une Pull Request

## 📞 Support

Pour toute question ou problème :
- Ouvrir une issue sur GitHub
- Contacter l'équipe de développement
- Consulter la documentation technique

---

**PanoTV** - Votre TV en direct, moderne et professionnelle 📺✨