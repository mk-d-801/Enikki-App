package enikki

import enikki.commons.EnikkiRecord
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberDialogState
import enikki.commons.getFileFromResource
import org.jetbrains.skia.Image
import enikki.commons.read_record_list
import java.io.File

// 絵日記をリスト表示
@Composable
private fun DataListScreen() {

    // データ取得
    val enikki_list = read_record_list(DataPath)
    var state_is_clickDialog by remember { mutableStateOf(false) }
    var record_memory by remember { mutableStateOf(EnikkiRecord()) }

    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color.LightGray)
            .padding(5.dp),
    ) {
        for (i in 0..enikki_list.size - 1) {
            val record = enikki_list.get(i)
            //println(enikki_list.title)
            sample_row(record) {
                println("Item $i clicked")
                state_is_clickDialog = true
                record_memory = record
            }
        }
    }

    // ダイアログを表示
    if (state_is_clickDialog) {
        list_dialog(record_memory) {
            state_is_clickDialog= false
        }
    }



}

@Composable
private fun list_dialog(record: EnikkiRecord, onClick: () -> Unit) {
    Dialog(
        title = "データの表示",
        state = rememberDialogState(width = 400.dp, height = 700.dp),
        onCloseRequest = onClick,
    ) {
        enikki_layout(record)
    }
}


@Composable
private fun sample_row(record: EnikkiRecord, onClickItem: () -> Unit = {}) {
    var img_file = File(record.img_path)
    if (img_file.exists() == false) {
        img_file = getFileFromResource("no_image.jpg")
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(5.dp))
            .padding(5.dp, 5.dp, 5.dp, 5.dp)
            .clickable { onClickItem() }
    ) {
        // 日付，天気，タイトル，コメントを表示
        Column(
            modifier = Modifier.height(100.dp).weight(1.1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = record.date.replace(" ","\n"),
                modifier = Modifier.padding(1.dp)
            )
            Text(
                text = record.weather,
                modifier = Modifier.padding(1.dp)
            )
        }

        Column(
            modifier = Modifier.height(100.dp).weight(1.3f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = record.title,
                modifier = Modifier.padding(1.dp)
            )
            Text(
                text = record.comment
            )
        }


        // 画像
        Image(
            bitmap = Image.makeFromEncoded(img_file!!.readBytes()).toComposeImageBitmap(),
            contentDescription = null,
            modifier = Modifier.height(100.dp).weight(1.3f),
            contentScale = ContentScale.Fit
        )

    }
}

// 絵日記データを表示
@Composable
private fun enikki_layout(enikki: EnikkiRecord) {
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
                value = enikki.date,
                onValueChange = {},
                modifier = Modifier.weight(5f),
                singleLine = true,
                maxLines = 1,
            )
        }

        // タイトル，天気，コメント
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
                value = enikki.title,
                onValueChange = { enikki.title = it },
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
                value = enikki.weather,
                onValueChange = { enikki.weather = it },
                modifier = Modifier.weight(5f),
                singleLine = true,
                maxLines = 1,
            )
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
                value = enikki.comment,
                onValueChange = { enikki.comment = it },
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

            }

            var img_file = File(enikki.img_path)
            if (img_file.exists() == false) {
                img_file = getFileFromResource("no_image.jpg")
            }
            // 画像
            Image(
                //painter = painterResource("no_image.jpg"),
                bitmap = Image.makeFromEncoded(img_file!!.readBytes()).toComposeImageBitmap(),
                contentDescription = "Sample",
                modifier = Modifier.weight(5f).border(0.01.dp, Color.Black),
                contentScale = ContentScale.Fit
            )
        }

    }
}

// メイン
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "絵日記アプリ",
        state = WindowState(width = 400.dp, height = 700.dp)
    ) {
        MaterialTheme {
            DataListScreen()
        }
    }
}