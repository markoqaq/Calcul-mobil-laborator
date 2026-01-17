# Lab6 - Image Gallery Application

## Descriere
Aplicația este o galerie de imagini cu 2 activități:
- **MainActivity**: Galerie cu navigare între imagini folosind Thread-uri
- **MainActivityAsync**: Galerie cu navigare între imagini folosind Coroutines (înlocuitor modern pentru AsyncTask)
- **DetailsActivity**: Ecran pentru editarea descrierii imaginii

## Componente

### 1. MainActivity (Thread-based) - VERSIUNEA CURENTĂ ACTIVĂ
- Utilizează **Thread** pentru simularea încărcării imaginilor
- Butoane: **Prev**, **Next**, **Details**
- Afișează imagini din `drawable` (img0.jpg - img4.jpg)
- Salvează modificările descrierilor

### 2. MainActivityAsync (Coroutines-based) - VERSIUNE ALTERNATIVĂ
- Utilizează **Kotlin Coroutines** (înlocuitor modern pentru AsyncTask depreciat)
- Aceeași funcționalitate ca MainActivity
- Pentru a folosi această versiune, schimbați în AndroidManifest.xml

### 3. DetailsActivity
- Permite editarea descrierii imaginii curente
- Buton **Save** - salvează modificările
- Buton **Cancel** - anulează modificările
- Datele sunt returnate la MainActivity prin ActivityResult

## Problema Rezolvată: Save nu funcționa

### Ce era greșit:
- MainActivity folosea `mutableStateOf` pentru descrieri, care se resetau
- Descrierile nu erau actualizate corect după întoarcerea din DetailsActivity
- `currentDescriptions` map era inițializat dar nu era sincronizat cu UI

### Soluția implementată:
1. **Păstrare persistentă**: `currentDescriptions` map stochează toate modificările
2. **ActivityResultLauncher**: Primește rezultatele din DetailsActivity
3. **Sincronizare UI**: După salvare, descrierea se actualizează în map și în UI
4. **Handler.post()**: Actualizează UI-ul pe main thread după operații Thread

## Cum să folosiți aplicația

### Versiunea Thread (implicită):
Aplicația funcționează direct cu MainActivity.

### Pentru versiunea AsyncTask/Coroutines:
Schimbați în `AndroidManifest.xml`:
```xml
<activity
    android:name=".MainActivityAsync"
    android:exported="true"
```

## Diferențe între Thread și AsyncTask/Coroutines

### Thread (MainActivity):
```kotlin
Thread {
    Thread.sleep(500) // Background work
    Handler(Looper.getMainLooper()).post {
        // Update UI on main thread
    }
}.start()
```

### Coroutines (MainActivityAsync):
```kotlin
coroutineScope.launch {
    val result = withContext(Dispatchers.IO) {
        delay(500) // Background work
        // Return result
    }
    // Update UI automatically on main thread
}
```

## Imagini folosite
- img0.jpg - img4.jpg (5 imagini din drawable)

## Tehnologii
- Kotlin
- Jetpack Compose
- Thread API
- Kotlin Coroutines (înlocuitor AsyncTask)
- Activity Result API

