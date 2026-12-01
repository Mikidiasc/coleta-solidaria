import org.jetbrains.kotlin.gradle.dsl.JvmTarget
plugins {
    // id("com.android.application")
  //  id("org.jetbrains.kotlin.android")
  //  id("com.google.gms.google-services")

    alias(libs.plugins.kotlin.compose) // Plugin do Firebase
    alias(libs.plugins.android.application)

    alias(libs.plugins.kotlin.android)

    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.coletasolidaria.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.coletasolidaria.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // ... mantenha buildTypes, compileOptions, buildFeatures, packaging e kotlinOptions
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true // RNF01
    }
    packaging {
        resources {
            excludes += "/META-INF/{2.1.0/LICENSE.md}"
        }
    }/*
    kotlinOptions {
        jvmTarget = "17"
    }*/


// For Android / JVM projects:
            kotlin {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.splashscreen)


    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)

    // Assistente de IA (RF16): Gemini via Firebase AI Logic + App Check
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    implementation("com.google.firebase:firebase-ai")
    implementation("com.google.firebase:firebase-appcheck-debug")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

/*
android {
    namespace = "com.coletasolidaria.app"
    compileSdk = 35 // Recomendado para dependências AndroidX/Compose mais recentes

    defaultConfig {
        applicationId = "com.coletasolidaria.app"
        minSdk = 26 // RNF06
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true // RNF01
    }
    packaging {
        resources {
            excludes += "/META-INF/{2.1.0/LICENSE.md}"
        }
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
*/
/*
android {   // w: file:///C:/coleta-solidaria/app/build.gradle.kts:14:1:
            // 'fun Project.android(configure: Action<BaseAppModuleExtension>):
            // Unit' is deprecated. Replaced by com.android.build.api.dsl.ApplicationExtension.
            // This class is not used for the public extensions in AGP when android.newDsl=true,
            // which is the default in AGP 9.0, and will be removed in AGP 10.0.

    namespace = "com.coletasolidaria.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.coletasolidaria.app"
        minSdk = 26 // RNF06
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true // RNF01
    }
    packaging {
        resources {
            excludes += "/META-INF/{2.1.0/LICENSE.md}"
        }
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
*/
/*
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // Compose BOM atualizado (gerencia ui, material3 e ícones de forma consistente)
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Compose Navigation 2.8.5+ (necessário para NavDestination.hasRoute)
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Kotlin Serialization (necessário para rotas @Serializable type-safe)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")

    // implementation(libs.kotlinx.serialization.json)

    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)    // RNF04


    // Testes
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2023.08.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")

    // ... outras dependências
    implementation("androidx.compose.material:material-icons-extended")
    //implementation(libs.androidx.compose.material3)
    // ...
}

*/
/*
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose (RNF01) & Material 3
    implementation(platform("androidx.compose:compose-bom:2023.08.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Compose Navigation (RNF03)
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Firebase BoM (Gerencia versões do Firebase automaticamente)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")        // RNF05
    implementation("com.google.firebase:firebase-database-ktx")

   // implementation(libs.kotlinx.serialization.json)

    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)    // RNF04


    // Testes
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2023.08.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")

    // ... outras dependências
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.compose.material3)
}*/

// import androidx.compose.material.icons.filled.Visibility
// import androidx.compose.material.icons.filled.VisibilityOff
// ui - components - ColetaSolidariaTextField - fun ColetaSolidariaTextField
// implementation(libs.androidx.compose.material.icons.extended)

// import androidx.compose.material.icons.filled.BarChart
// ui - navigation - ColetaSolidariaBottomBar - private val bottomNavItems = listOf( - BottomNavItem( - icon = Icons.Default.BarChart

// import androidx.navigation.NavDestination.Companion.hasRoute
// ui - navigation - ColetaSolidariaBottomBar - fun ColetaSolidariaBottomBar(navController: NavController) { - NavigationBarItem( -
    // popUpTo(ColetaSolidariaDestination.Home){
    // saveState = true
    //    launchSingleTop = true
    //  restoreState = true

 // import kotlinx.serialization.Serializable
 //   implementation(libs.kotlinx.serialization.json)
 // ui - navigation - sealed interface ColetaSolidariaDestination {

 // ui - navigation -  fun ColetaSolidariaNavHost() { - popUpTo(ColetaSolidariaDestination.Welcome) { inclusive = true }

 // ui - screens - home - components - fun BalanceHeader(
 // import androidx.compose.material.icons.automirrored.filled.TrendingDown
 // import androidx.compose.material.icons.automirrored.filled.TrendingUp

// ui - screens - home - components - fun TransactionItem(
// import androidx.compose.material.icons.automirrored.filled.TrendingUp
// import androidx.compose.material.icons.filled.AttachMoney
// import androidx.compose.material.icons.filled.DirectionsCar
// import androidx.compose.material.icons.filled.Fastfood
// import androidx.compose.material.icons.filled.LocalHospital
// import androidx.compose.material.icons.filled.School
// import androidx.compose.material.icons.filled.Sell
// import androidx.compose.material.icons.filled.SportsEsports
// import androidx.compose.material.icons.filled.Work

// ui - screens - home - fun HomeScreen( -

// import androidx.compose.material.icons.automirrored.filled.Logout
// import androidx.compose.material3.HorizontalDivider
// import androidx.lifecycle.compose.collectAsStateWithLifecycle
// val uiState by viewmodel.uiState.collectAsStateWithLifecycle()
// color = MaterialTheme.colorScheme.surfaceContainerLowest
// HorizontalDivider(
// imageVector = Icons.AutoMirrored.Filled.Logout,

//ui - screens - login - fun LoginScreen(
// import androidx.lifecycle.compose.collectAsStateWithLifecycle
// val uiState by viewModel.uiState.collectAsStateWithLifecycle()
// containerColor = MaterialTheme.colorScheme.surfaceContainerLowest

//ui - screens - signup - fun SignUpScreen(
// import androidx.lifecycle.compose.collectAsStateWithLifecycle
// val uiState by viewModel.uiState.collectAsStateWithLifecycle()
// containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
// imageVector = Icons.AutoMirrored.Filled.ArrowForward,

// ui - screens - transaction -components - fun CategoryDropdown(
// import androidx.compose.material.icons.filled.Sell
// import androidx.compose.material3.ExposedDropdownMenuAnchorType
// Icon(imageVector = Icons.Default.Sell, contentDescription = null)
// .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable)

// ui - screens - transaction -components - fun DatePickerField(
// import androidx.compose.material.icons.filled.CalendarMonth
// Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null)

// ui - screens - transaction -components - fun TransactionTypeToggle(
// .background(MaterialTheme.colorScheme.surfaceContainerHigh)

//




