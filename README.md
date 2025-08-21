# PanoTV - Professional Android Streaming App

PanoTV is a modern, professional Android streaming application that allows users to watch live TV channels online. Built with the latest Android development practices and featuring a clean, intuitive design.

## 🚀 Features

### Core Functionality
- **Live TV Streaming**: Watch live TV channels with HLS/M3U8 support
- **ExoPlayer Integration**: Professional video playback with buffering indicators
- **Dynamic Channel Loading**: Channels loaded from online JSON configuration
- **Categories**: Organize channels by Sports, News, Movies, Series, Kids, Music, and Documentaries
- **Search Functionality**: Search channels by name or description
- **Favorites System**: Save favorite channels locally with TinyDB-like functionality

### User Experience
- **Modern UI Design**: Clean, professional interface with Material Design principles
- **Dark Mode**: Default dark theme with toggle option
- **French Localization**: Complete French language support
- **Splash Screen**: Beautiful animated splash screen with gradient background
- **Pull to Refresh**: Refresh channel data with swipe gesture
- **Swipe to Remove**: Remove favorites with swipe gesture

### Video Player Features
- **Full-Screen Support**: Seamless landscape/portrait mode switching
- **Custom Controls**: Professional video player controls
- **Blurred Backgrounds**: Aesthetic blurred channel logo backgrounds
- **Live Indicators**: Show live status and quality badges
- **Error Handling**: Graceful error handling with retry options

### Technical Features
- **Offline Storage**: Local favorites storage with SharedPreferences
- **Network Handling**: Robust network error handling and fallback data
- **Responsive Design**: Adaptive grid layouts for different screen sizes
- **Performance Optimized**: Efficient image loading with Glide
- **Modern Architecture**: MVVM pattern with LiveData and ViewModels

## 🎨 Design System

### Color Palette
- **Primary**: Dark Blue (#1E1E2F) - Main background
- **Secondary**: White (#FFFFFF) - Content cards and text
- **Accent**: Orange (#FF6F3C) - Buttons, highlights, and interactive elements

### Typography
- **Headings**: Poppins Bold, 20-24pt
- **Body Text**: Roboto Medium, 14-16pt
- **Captions**: Roboto Regular, 12pt

### UI Components
- **Cards**: Material Design cards with rounded corners and elevation
- **Buttons**: Custom styled buttons with ripple effects
- **Navigation**: Bottom navigation with smooth transitions
- **Loading**: Custom progress indicators with brand colors

## 📱 Screenshots

The app features:
- **Splash Screen**: Animated logo with gradient background
- **Home Screen**: Category tabs and channel grid layout
- **Video Player**: Full-screen player with custom controls
- **Favorites**: Grid of saved channels with empty state
- **Settings**: Theme toggle, about info, and app preferences

## 🛠 Technical Stack

### Android Components
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)
- **Language**: Kotlin
- **Architecture**: MVVM with LiveData

### Key Libraries
- **ExoPlayer 2.19.1**: Professional video streaming
- **Retrofit 2.9.0**: Network requests and JSON parsing
- **Glide 4.16.0**: Efficient image loading and caching
- **Material Components**: Modern UI components
- **Navigation Component**: Fragment navigation
- **Gson**: JSON serialization/deserialization

### Data Management
- **SharedPreferences**: Local storage for favorites and settings
- **Repository Pattern**: Clean data layer architecture
- **Network Caching**: Efficient API response handling

## 📊 JSON Data Structure

The app loads channel data from a remote JSON file with this structure:

```json
{
  "version": "1.0",
  "last_updated": "2024-01-15T10:00:00Z",
  "categories": [
    {
      "id": "sports",
      "name": "Sports",
      "color": "#FF6F3C"
    }
  ],
  "channels": [
    {
      "id": "tf1",
      "name": "TF1",
      "description": "Première chaîne généraliste française",
      "logo_url": "https://example.com/logo.png",
      "stream_url": "https://example.com/stream.m3u8",
      "category": "news",
      "language": "fr",
      "quality": "HD",
      "country": "France"
    }
  ]
}
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK API 24+
- Gradle 8.0+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Update the JSON URL in `ApiConstants.kt`
5. Build and run the app

### Configuration
1. **JSON Data Source**: Update `BASE_URL` in `ApiConstants.kt` with your JSON hosting URL
2. **App Branding**: Replace logo resources in `res/drawable/`
3. **Colors**: Customize color scheme in `res/values/colors.xml`
4. **Strings**: Update app name and descriptions in `res/values/strings.xml`

## 📋 Project Structure

```
app/
├── src/main/java/com/panotv/streaming/
│   ├── data/
│   │   ├── api/          # Network API interfaces
│   │   ├── local/        # Local storage (SharedPreferences)
│   │   ├── model/        # Data models (Channel, Category)
│   │   └── repository/   # Repository pattern implementations
│   ├── ui/
│   │   ├── adapters/     # RecyclerView adapters
│   │   ├── favorites/    # Favorites screen
│   │   ├── home/         # Home screen with channels
│   │   ├── main/         # Main activity and navigation
│   │   ├── player/       # Video player screen
│   │   ├── settings/     # Settings and about screens
│   │   └── splash/       # Splash screen
│   ├── utils/            # Utility classes
│   └── PanoTVApplication.kt
└── src/main/res/
    ├── drawable/         # Vector icons and backgrounds
    ├── font/            # Custom fonts (Poppins, Roboto)
    ├── layout/          # XML layouts
    ├── menu/            # Navigation menus
    ├── navigation/      # Navigation graph
    ├── values/          # Colors, strings, themes
    └── xml/             # App configuration files
```

## 🔧 Customization

### Adding New Channels
1. Update your JSON file with new channel data
2. The app automatically loads new channels on refresh
3. No app update required for content changes

### Changing Themes
- Modify colors in `res/values/colors.xml`
- Update theme styles in `res/values/themes.xml`
- Customize component styles as needed

### Adding Languages
1. Create new `res/values-{language}/strings.xml`
2. Translate all string resources
3. Test with device language settings

## 🐛 Troubleshooting

### Common Issues
- **Video not playing**: Check stream URL format (HLS/M3U8)
- **Network errors**: Verify JSON URL accessibility
- **Image loading**: Ensure logo URLs are accessible
- **Build errors**: Clean and rebuild project

### Debug Features
- Tap version in settings 7 times for debug info
- Check LogCat for detailed error messages
- Use sample JSON data for testing

## 📄 License

This project is created as a professional streaming app template. Customize and use according to your needs.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📞 Support

For technical support or questions:
- Check the documentation
- Review the code comments
- Create an issue on GitHub

---

**PanoTV** - Professional streaming made simple ✨