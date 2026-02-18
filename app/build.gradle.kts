plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    //aggiungo il plugin ksp importato in libs.versions.toml
    alias(libs.plugins.ksp)

    //plugin Hilt
    alias(libs.plugins.hilt)

    //aggiunto il pligin serialization
    alias(libs.plugins.serialization)

    // secrets per google maps
    alias(libs.plugins.secrets)
}

android {
    namespace = "com.maikol.quakeguard"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.maikol.quakeguard"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.material3)
    implementation(libs.ui)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //libreria per richieste internet [Retrofit]
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // google Dagger Hilt (Per dependency injection)
    /*
        lo utilizziamo per poter usare Retrofit
        perché la nostra applicazione è strutturata su tre livelli (package) [UI-layer | Domain-layer | Data-layer]
        Ci serve per implementare le nostre istanze.

        La dependency injection ci serve per far in modo che nel view model posso chiedere a Hilt di passarmi
        un istanza si un api di cui ho bisogno piuttosto che crearla rigidamente li.

        // Il ViewModel si "costruisce" da solo il servizio. È rigido!
        val api = Retrofit.Builder().baseUrl("...").build().create(MioApi::class.java)

        //piuttosto con hilt:
        @HiltViewModel
        class MioViewModel @Inject constructor(
            private val api: MioApi // Hilt la "inietta" qui dentro automaticamente
        ) : ViewModel() { ... }
    */
    implementation("com.google.dagger:hilt-android:2.57.2") //core di Hilt
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0") //per far funzionare Hilt con Compose
    ksp("com.google.dagger:hilt-android-compiler:2.57.2") //compiler di Hilt importato tramite il plugin ksp
    //[importato in libs.versions.toml perché deve stare in build gradle sia di app che del progetto]

    //librerie per database [RoomDatabase]
    implementation("androidx.room:room-runtime:2.8.4") //core
    implementation("androidx.room:room-ktx:2.8.4") //api riscritte in kotlin
    ksp("androidx.room:room-compiler:2.8.4") //compilatore per le annotazioni

    //librerie per la navigazione [Navigation3]
    //con + utilizzo l'ultima versione
    implementation("androidx.navigation3:navigation3-runtime:+") //core
    implementation("androidx.navigation3:navigation3-ui:+")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0") // per la serializzazione


    //librerie per la mappa di google

    //per usare la mappa
    implementation("com.google.android.gms:play-services-maps:19.2.0") //18.1.0 [prof]
    //per usare la mappa su compose
    implementation("com.google.maps.android:maps-compose:6.12.2")
    //ottenere la posizione dell'utente con i google play services
    //usa la posizione ottenuta dall'ultima app [ottimizza il gps]
    implementation("com.google.android.gms:play-services-location:21.3.0") //21.3.0 [prof]
    //permessi runtime
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    //Icons
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    //preferences data store per salvare coppie chiave valore in memoria
    implementation("androidx.datastore:datastore-preferences:1.1.1")

}
