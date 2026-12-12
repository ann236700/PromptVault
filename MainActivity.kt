package com.example.promptvault

import android.content.Intent
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.promptvault.data.Prompt
import com.example.promptvault.viewmodel.PromptViewModel

private val Context.dataStore by preferencesDataStore(name = "user_settings")
private val DARK_MODE = booleanPreferencesKey("dark_mode")

private val Purple = Color(0xFF695BE7)
private val Ink = Color(0xFF20213A)
private val categories = listOf("All") + com.example.promptvault.data.PromptCatalog.categories + "Other"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { PromptVaultApp() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptVaultApp(vm: PromptViewModel = viewModel()) {
    val prompts by vm.prompts.collectAsState()
    val favorites by vm.favorites.collectAsState()
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var tab by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Prompt?>(null) }
    var editing by remember { mutableStateOf<Prompt?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var moreMenu by remember { mutableStateOf(false) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            try {
                val array = JSONArray()
                prompts.forEach { p -> array.put(JSONObject().put("title", p.title).put("category", p.category).put("description", p.description).put("body", p.body)) }
                context.contentResolver.openOutputStream(uri)?.use { it.write(array.toString(2).toByteArray()) }
                Toast.makeText(context, "Prompt collection exported", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) { Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: "[]"
                val array = JSONArray(raw)
                val imported = (0 until array.length()).mapNotNull { i ->
                    val o = array.optJSONObject(i) ?: return@mapNotNull null
                    val title = o.optString("title").trim(); val body = o.optString("body").trim()
                    if (title.isBlank() || body.isBlank()) null else Prompt(title=title, category=o.optString("category", "Other"), description=o.optString("description", "Imported prompt"), body=body)
                }
                vm.importPrompts(imported)
                Toast.makeText(context, "Imported ${imported.size} prompts", Toast.LENGTH_LONG).show()
            } catch (e: Exception) { Toast.makeText(context, "Import failed. Choose a PromptVault JSON file.", Toast.LENGTH_LONG).show() }
        }
    }
    val dark by context.dataStore.data.map { it[DARK_MODE] ?: false }.collectAsState(initial = false)
    val sourcePrompts = when (tab) { 1 -> favorites; 2 -> prompts.filter { it.usageCount > 0 }.sortedByDescending { it.usageCount }; else -> prompts }
    val shown = sourcePrompts.filter {
        (category == "All" || it.category == category) &&
        (search.isBlank() || it.title.contains(search, true) || it.description.contains(search, true) || it.body.contains(search, true))
    }
    val scheme = if (dark) darkColorScheme(primary=Color(0xFFB6AEFF), background=Color(0xFF151522), surface=Color(0xFF222235)) else lightColorScheme(primary=Purple, background=Color(0xFFF7F7FC), surface=Color.White)
    MaterialTheme(colorScheme=scheme) {
        Scaffold(containerColor=MaterialTheme.colorScheme.background, topBar={
            TopAppBar(title={ Column { Text("PromptVault", fontWeight=FontWeight.ExtraBold, color=MaterialTheme.colorScheme.onSurface); Text("Your AI prompt library", style=MaterialTheme.typography.labelMedium, color=MaterialTheme.colorScheme.onSurfaceVariant) } }, actions={
                IconButton(onClick={ scope.launch { context.dataStore.edit { it[DARK_MODE] = !dark } } }) { Icon(if(dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme") }
                Box {
                    IconButton(onClick={ moreMenu=true }) { Icon(Icons.Default.MoreVert, "More options") }
                    DropdownMenu(expanded=moreMenu, onDismissRequest={moreMenu=false}) {
                        DropdownMenuItem(text={Text("Export prompts")}, leadingIcon={Icon(Icons.Default.FileUpload, null)}, onClick={moreMenu=false;exportLauncher.launch("promptvault-backup.json")})
                        DropdownMenuItem(text={Text("Import prompts")}, leadingIcon={Icon(Icons.Default.FileDownload, null)}, onClick={moreMenu=false;importLauncher.launch(arrayOf("application/json", "text/json"))})
                    }
                }
                IconButton(onClick={ editing=null; showEditor=true }) { Icon(Icons.Default.AddCircle, "Add prompt", tint=Purple) }
            })
        }, bottomBar={ NavigationBar {
            NavigationBarItem(selected=tab==0, onClick={tab=0}, icon={Icon(Icons.Default.Explore,"Browse")}, label={Text("Explore")})
            NavigationBarItem(selected=tab==1, onClick={tab=1}, icon={Icon(Icons.Default.Favorite,"Favourites")}, label={Text("Saved")})
            NavigationBarItem(selected=tab==2, onClick={tab=2}, icon={Icon(Icons.Default.History,"Recently used")}, label={Text("Recent")})
        } }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(horizontal=14.dp, vertical=13.dp), verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint=MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(value=search, onValueChange={search=it}, modifier=Modifier.weight(1f), singleLine=true, textStyle=LocalTextStyle.current.copy(color=MaterialTheme.colorScheme.onSurface), decorationBox={ inner -> if(search.isEmpty()) Text("Search prompts, topics or keywords…", color=MaterialTheme.colorScheme.onSurfaceVariant); inner() })
                    if(search.isNotEmpty()) IconButton(onClick={search=""}) { Icon(Icons.Default.Close,"Clear search") }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment=Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text(when(tab) { 1 -> "Your favourites"; 2 -> "Recently used"; else -> "Discover prompts" }, fontSize=23.sp, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.onSurface)
                        Text("${shown.size} prompts ready to use", color=MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick={category="All";search=""}) { Text("Reset filters") }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    categories.forEach { c -> FilterChip(selected=category==c, onClick={category=c}, label={Text(c)}, leadingIcon=if(category==c) {{Icon(Icons.Default.Check, null, Modifier.size(16.dp))}} else null) }
                }
                Spacer(Modifier.height(12.dp))
                if (shown.isEmpty()) {
                    Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                        Icon(Icons.Default.Inbox, null, Modifier.size(48.dp), tint=MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp)); Text(when(tab) { 1 -> "No favourites yet"; 2 -> "Nothing used yet"; else -> "No prompts found" }, fontWeight=FontWeight.SemiBold)
                        Text(when(tab) { 1 -> "Tap the heart on a prompt to save it."; 2 -> "Copy a prompt to add it to your recent list."; else -> "Try another search or add your own prompt." }, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyVerticalGrid(columns=GridCells.Adaptive(minSize=270.dp), modifier=Modifier.weight(1f), contentPadding=PaddingValues(bottom=16.dp), horizontalArrangement=Arrangement.spacedBy(12.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        items(shown, key={it.id}) { prompt -> PromptCard(prompt, onOpen={selected=prompt}, onFavorite={vm.toggleFavorite(prompt.id)}) }
                    }
                }
            }
        }
        selected?.let { prompt -> PromptDetail(prompt, onDismiss={selected=null}, onFavorite={vm.toggleFavorite(prompt.id)}, onEdit={editing=prompt;showEditor=true;selected=null}, onDelete={vm.delete(prompt);selected=null}, onUse={vm.recordUse(prompt.id)}) }
        if(showEditor) PromptEditor(existing=editing, onDismiss={showEditor=false;editing=null}, onSave={vm.save(it);showEditor=false;editing=null})
    }
}

@Composable
private fun PromptCard(prompt: Prompt, onOpen:()->Unit, onFavorite:()->Unit) {
    Card(onClick=onOpen, modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(18.dp), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), elevation=CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Surface(color=Purple.copy(alpha=.12f), shape=RoundedCornerShape(9.dp)) { Text(prompt.category, Modifier.padding(horizontal=10.dp, vertical=6.dp), color=Purple, fontSize=11.sp, fontWeight=FontWeight.SemiBold) }
                Spacer(Modifier.weight(1f)); IconButton(onClick=onFavorite, modifier=Modifier.size(32.dp)) { Icon(if(prompt.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Toggle favourite", tint=if(prompt.favorite) Color(0xFFE35D7A) else MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Spacer(Modifier.height(12.dp)); Text(prompt.title, fontWeight=FontWeight.Bold, fontSize=17.sp, color=MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(5.dp)); Text(prompt.description, color=MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.bodyMedium, maxLines=2)
            Spacer(Modifier.height(14.dp)); Row(verticalAlignment=Alignment.CenterVertically) { Text("${prompt.usageCount} uses", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=11.sp); Spacer(Modifier.weight(1f)); Text("View prompt  →", color=Purple, fontWeight=FontWeight.SemiBold, fontSize=12.sp) }
        }
    }
}

@Composable
private fun PromptDetail(prompt: Prompt, onDismiss:()->Unit, onFavorite:()->Unit, onEdit:()->Unit, onDelete:()->Unit, onUse:()->Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var editableBody by remember(prompt.id) { mutableStateOf(prompt.body) }
    AlertDialog(onDismissRequest=onDismiss, title={ Text(prompt.title, fontWeight=FontWeight.Bold) }, text={
        Column(Modifier.heightIn(max=480.dp).verticalScroll(rememberScrollState())) {
            Text(prompt.category.uppercase(), color=Purple, fontSize=11.sp, fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(8.dp)); Text(prompt.description, color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp)); Text("PROMPT", fontSize=11.sp, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp)); Text("Replace the [bracketed fields] with your own details before copying.", color=MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(6.dp)); OutlinedTextField(value=editableBody, onValueChange={editableBody=it}, modifier=Modifier.fillMaxWidth(), minLines=7, maxLines=14)
            Spacer(Modifier.height(14.dp)); Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={clipboard.setText(AnnotatedString(editableBody));onUse()}) { Icon(Icons.Default.ContentCopy,null,Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Copy") }
                OutlinedButton(onClick={ val send=Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_TEXT, "${prompt.title}\n\n${editableBody}") }; context.startActivity(Intent.createChooser(send,"Share prompt")) }) { Icon(Icons.Default.Share,null,Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Share") }
            }
        }
    }, confirmButton={ TextButton(onClick=onDismiss) { Text("Done") } }, dismissButton={ Row { TextButton(onClick=onFavorite) { Text(if(prompt.favorite) "Unfavourite" else "Favourite") }; TextButton(onClick=onEdit) { Text("Edit") }; TextButton(onClick=onDelete) { Text("Delete", color=Color(0xFFD14F5F)) } } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromptEditor(existing: Prompt?, onDismiss:()->Unit, onSave:(Prompt)->Unit) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Writing") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var body by remember { mutableStateOf(existing?.body ?: "") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest=onDismiss, title={Text(if(existing==null) "Create a prompt" else "Edit prompt")}, text={
        Column(Modifier.heightIn(max=520.dp).verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(title,{title=it},label={Text("Prompt title")},singleLine=true,modifier=Modifier.fillMaxWidth())
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded=expanded,onExpandedChange={expanded=it}) {
                OutlinedTextField(value=category, onValueChange={}, label={Text("Category")}, modifier=Modifier.menuAnchor().fillMaxWidth(), readOnly=true, trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(expanded)})
                ExposedDropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) { (categories.filter{it!="All"}).distinct().forEach { c -> DropdownMenuItem(text={Text(c)},onClick={category=c;expanded=false}) } }
            }
            OutlinedTextField(description,{description=it},label={Text("Short description")},modifier=Modifier.fillMaxWidth(),minLines=2)
            OutlinedTextField(body,{body=it},label={Text("Prompt text")},modifier=Modifier.fillMaxWidth(),minLines=6)
            if(error) Text("Please enter a title and prompt text.", color=MaterialTheme.colorScheme.error)
        }
    }, confirmButton={ Button(onClick={ if(title.isBlank()||body.isBlank()) error=true else onSave(Prompt(id=existing?.id?:0,title=title.trim(),category=category,description=description.trim(),body=body.trim(),favorite=existing?.favorite?:false,createdAt=existing?.createdAt?:System.currentTimeMillis(),usageCount=existing?.usageCount?:0)) }) { Text("Save prompt") } }, dismissButton={ TextButton(onClick=onDismiss) { Text("Cancel") } })
}
