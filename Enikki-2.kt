package enikki

import enikki.commons.EnikkiRecord
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import enikki.commons.dl_object_detection
import enikki.commons.getFileFromResource
import enikki.commons.get_current_date
import enikki.commons.get_weather_data
import enikki.commons.http_get
import org.jetbrains.skia.Image
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter


// データの保存
val DataDir = "data"

// 画像データの保存
val ImgDir = DataDir + "/img"

// 保存ファイル名
val DataPath = DataDir + "/data.csv"

val InitImgList: Array<String> = arrayOf(
    "no_image.jpg", "cat.jpg", "dog.jpg",
    "sunny.jpg", "cloudy.jpg"
)


// メインの画面
@Composable
private fun SaveScreen() {
    // 現在の時刻
    val now_date = get_current_date()
    // 画像の初期値
    val init_img = getFileFromResource("no_image.jpg")

    // 天気取得のURL
    val url = "https://www.jma.go.jp/bosai/forecast/data/forecast/340000.json"

    var state_date by remember { mutableStateOf(now_date) }                     // 日付
    var state_title by remember { mutableStateOf("") }                    // タイトル
    var state_weather by remember { mutableStateOf("") }                  // 天気
    var state_comment by remember { mutableStateOf("") }                  // コメント
    var state_initImgIndex by remember { mutableStateOf(0) }              // 画像インデックス
    var state_imgfile by remember { mutableStateOf<File?>(init_img) }          // 画像
    var state_is_openFileDialog by remember { mutableStateOf(false) }     // ファイル選択
    var state_is_openErrorDialog by remember { mutableStateOf(false) }    // メッセージ
    var state_is_openSuccessDialog by remember { mutableStateOf(false) }  // メッセージ

    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 日付
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "日付",
                //fontSize = 10.sp,
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = state_date,
                onValueChange = { state_date = it },
                modifier = Modifier.weight(5f),
                singleLine = true,
                maxLines = 1,
            )
        }

        // タイトル
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "タイトル",
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = state_title,
                onValueChange = { state_title = it },
                modifier = Modifier.weight(5f),
                singleLine = true,
                maxLines = 1,
            )
        }

        // 天気
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "天気",
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = state_weather,
                onValueChange = { state_weather = it },
                modifier = Modifier.weight(3f),
                singleLine = true,
                maxLines = 1,
            )
            Button(
                modifier = Modifier.padding(5.dp, 0.dp, 0.dp, 0.dp).weight(2f),
                onClick = {
                    println("btn clicked, weather")
                    // 天気を取得
                    val thread = Thread() {
                        runCatching {
                            http_get(url)
                        }.onSuccess {
                            println("URL: $it")
                            val weather = get_weather_data(url)
                            state_weather = weather
                        }.onFailure {
                            println("URL: $it")
                            state_weather = "エラー"
                        }
                    }.start()
                }
            ) {
                Text(text = "取得")
            }
        }

        // コメント
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "コメント",
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = state_comment,
                onValueChange = { state_comment = it },
                modifier = Modifier.weight(5f).height(80.dp),
            )
        }

        // 画像
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp).weight(1.2f),
            ) {
                Text(
                    text = "画像",
                    modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 30.dp),
                )
                // 画像変更
                Button(
                    onClick = {
                        println("btn clicked, change img")
                        state_initImgIndex++
                        if (state_initImgIndex > InitImgList.size - 1) {
                            state_initImgIndex = 0
                        }
                        val name = InitImgList.get(state_initImgIndex)
                        state_imgfile = getFileFromResource(name)
                    }
                ) {
                    Text(text = "変更")
                }
                // 選択
                Button(
                    onClick = {
                        println("btn clicked, select file")
                        state_is_openFileDialog = true
                    }
                ) {
                    Text(text = "選択")
                }
                // 認識
                Button(
                    onClick = {
                        println("btn clicked, dl")
                        if (state_imgfile != null){
                            try {
                                dl_object_detection(state_imgfile!!)
                            } catch (e: Exception) {
                                println("Error!: $e")
                            }
                            // 画像認識
                        }
                    }
                ) {
                    Text(text = "認識")
                }
            }

            // 画像
            Image(
                //painter = painterResource("no_image.jpg"),
                bitmap = Image.makeFromEncoded(state_imgfile!!.readBytes()).toComposeImageBitmap(),
                contentDescription = "Sample",
                modifier = Modifier.weight(5f).border(0.01.dp, Color.Black),
                contentScale = ContentScale.Fit
            )
        }

        // ボタン
        Row(
            modifier = Modifier.padding(0.dp, 0.dp, 5.dp, 5.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 入力クリア
            Button(
                modifier = Modifier.padding(5.dp, 5.dp, 0.dp, 0.dp).weight(1f),
                onClick = {
                    println("btn clicked, clear")
                    state_date = ""
                    state_title = ""
                    state_weather = ""
                    state_comment = ""
                }
            ) {
                Text(text = "入力クリア")
            }
            // 保存
            Button(
                modifier = Modifier.padding(5.dp, 5.dp, 0.dp, 0.dp).weight(1f),
                onClick = {
                    println("btn clicked, save data")
                    // Recordクラス
                    val record = EnikkiRecord()
                    record.date = state_date
                    record.title = state_title
                    record.weather = state_weather
                    record.comment = state_comment
                    record.img_path = state_imgfile.toString()
                    // 保存
                    val is_success = record.save_data(DataDir)
                    if (is_success == true) {
                        // 保存成功
                        println("ok")
                        state_is_openSuccessDialog = true
                    } else {
                        // 保存失敗
                        println("save failed")
                        state_is_openErrorDialog = true
                    }
                }
            ) {
                Text(text = "保存")
            }
        }

        // ファイル選択
        if (state_is_openFileDialog) {
            FileDialog(mode = FileDialog.LOAD,
                filenameFilter = { _, name -> name?.matches(Regex("(.+\\.jpg)|(.+\\.png)|(.+\\.gif)")) ?: false },
                onCloseRequest = { directory, file ->
                    state_is_openFileDialog = false
                    if (directory != null && file != null) {
                        println(File(directory, file).absolutePath)
                        state_imgfile = File(directory, file)
                    }
                })
        }

        if (state_is_openSuccessDialog) {
            MessageDialog("データが正常に保存されました。") {
                state_is_openSuccessDialog = false
            }
        }
        if (state_is_openErrorDialog) {
            MessageDialog("入力にエラーがあります。") {
                state_is_openErrorDialog = false
            }
        }

    }
}

// メッセージ
@Composable
private fun MessageDialog(msg: String, onClick: () -> Unit = {}) {
    Dialog(
        title = "メッセージ",
        state = rememberDialogState(width = 200.dp, height = 200.dp),
        onCloseRequest = onClick,
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Text(msg, modifier = Modifier.weight(1f))
            Button(
                onClick = onClick
            ) {
                Text(text = "閉じる")
            }
        }
    }
}

// ファイル選択
@Composable
private fun FileDialog(
    parent: Frame? = null, title: String = "Choose a file", mode: Int = FileDialog.LOAD,
    filenameFilter: FilenameFilter? = null,
    onCloseRequest: (directory: String?, result: String?) -> Unit
) = AwtWindow(
    create = {
        object : FileDialog(parent, title, mode) {
            init {
                filenameFilter?.let { setFilenameFilter(filenameFilter) }
            }

            override fun setVisible(value: Boolean) {
                super.setVisible(value)
                if (value) {
                    onCloseRequest(directory, file)
                }
            }
        }
    }, dispose = FileDialog::dispose
)

// メイン
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "絵日記保存",
        state = WindowState(width = 400.dp, height = 700.dp)
    ) {
        MaterialTheme {
            SaveScreen()
        }
    }
}