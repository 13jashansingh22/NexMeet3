import 'package:flutter/material.dart';

// Instagram Theme Colors
class InstagramColors {
  // Main brand colors
  static const Color primaryGradientStart = Color(0xFFFD1D1D); // Instagram red
  static const Color primaryGradientEnd = Color(0xFFF77737);   // Instagram orange
  static const Color accentPink = Color(0xFFF50A65);            // Instagram pink
  static const Color accentPurple = Color(0xFFC13584);          // Instagram purple
  
  // Backgrounds
  static const Color dark = Color(0xFF0F0F0F);
  static const Color darkCard = Color(0xFF1A1A1A);
  static const Color darkBorder = Color(0xFF262626);
  
  // Text colors
  static const Color textPrimary = Color(0xFFFFFFFF);
  static const Color textSecondary = Color(0xFFB3B3B3);
  static const Color textTertiary = Color(0xFF8A8A8A);
  
  // Success/Error
  static const Color success = Color(0xFF31A24C);
  static const Color error = Color(0xFFED4956);
}

class InstagramTheme {
  static final darkTheme = ThemeData(
    useMaterial3: true,
    brightness: Brightness.dark,
    scaffoldBackgroundColor: InstagramColors.dark,
    colorScheme: ColorScheme.dark(
      primary: InstagramColors.accentPurple,
      secondary: InstagramColors.accentPink,
      surface: InstagramColors.darkCard,
      error: InstagramColors.error,
    ),
    appBarTheme: AppBarTheme(
      backgroundColor: InstagramColors.dark,
      elevation: 0,
      centerTitle: true,
      titleTextStyle: TextStyle(
        color: InstagramColors.textPrimary,
        fontSize: 18,
        fontWeight: FontWeight.w600,
      ),
    ),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: InstagramColors.darkCard,
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(8),
        borderSide: BorderSide(color: InstagramColors.darkBorder),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(8),
        borderSide: BorderSide(color: InstagramColors.darkBorder),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(8),
        borderSide: BorderSide(color: InstagramColors.accentPurple, width: 2),
      ),
      hintStyle: TextStyle(color: InstagramColors.textSecondary),
      labelStyle: TextStyle(color: InstagramColors.textSecondary),
      contentPadding: EdgeInsets.symmetric(horizontal: 16, vertical: 14),
    ),
    textButtonTheme: TextButtonThemeData(
      style: TextButton.styleFrom(
        foregroundColor: InstagramColors.accentPurple,
      ),
    ),
    elevatedButtonTheme: ElevatedButtonThemeData(
      style: ElevatedButton.styleFrom(
        backgroundColor: InstagramColors.accentPurple,
        foregroundColor: Colors.white,
        padding: EdgeInsets.symmetric(horizontal: 32, vertical: 12),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        elevation: 0,
      ),
    ),
    textTheme: TextTheme(
      displayLarge: TextStyle(
        color: InstagramColors.textPrimary,
        fontSize: 28,
        fontWeight: FontWeight.bold,
      ),
      titleLarge: TextStyle(
        color: InstagramColors.textPrimary,
        fontSize: 18,
        fontWeight: FontWeight.w600,
      ),
      bodyLarge: TextStyle(
        color: InstagramColors.textPrimary,
        fontSize: 14,
      ),
      bodyMedium: TextStyle(
        color: InstagramColors.textSecondary,
        fontSize: 13,
      ),
      labelSmall: TextStyle(
        color: InstagramColors.textTertiary,
        fontSize: 12,
      ),
    ),
  );
}

