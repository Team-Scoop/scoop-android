import java.net.URI
import java.security.MessageDigest

// 스티커 가져오기 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.intake.impl"
}

// Interactive Segmenter 모델(약 30MB)은 저장소에 넣지 않고 빌드할 때 내려받아 assets에 담는다.
// TODO: 추후 누끼 고도화 시 변동 가능성
abstract class DownloadSegmentationModel : DefaultTask() {
    @get:Input
    abstract val url: Property<String>

    @get:Input
    abstract val sha256: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun download() {
        val bytes = URI(url.get()).toURL().readBytes()
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
        check(value = actual == sha256.get()) { "모델 파일의 SHA-256이 다르다: $actual" }
        outputDirectory.file("interactive_segmentation.task").get().asFile.writeBytes(array = bytes)
    }
}

androidComponents {
    onVariants { variant ->
        val downloadModel = tasks.register<DownloadSegmentationModel>(
            name = "download${variant.name.replaceFirstChar { it.uppercase() }}SegmentationModel",
        ) {
            url.set(
                "https://huggingface.co/litert-community/MediaPipe-InteractiveSegmenter-MagicTouch" +
                    "/resolve/61de3ef0dcf18e1ad21636bb206439dff5cf516d/interactive_segmentation.task",
            )
            sha256.set("38431bc66b883404e8397f74c3579404315b9b52b04a46c6346fe906a7309b03")
        }
        variant.sources.assets?.addGeneratedSourceDirectory(
            taskProvider = downloadModel,
            wiredWith = DownloadSegmentationModel::outputDirectory,
        )
    }
}

dependencies {
    implementation(project(":domain:sticker"))
    implementation(project(":feature:intake:api"))

    implementation(libs.activity.compose)
    implementation(libs.mediapipe.tasks.vision)

    testImplementation(libs.junit)
}
