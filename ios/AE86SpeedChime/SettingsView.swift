import SwiftUI
import UniformTypeIdentifiers

struct SettingsView: View {
    @EnvironmentObject private var speedManager: SpeedMonitorManager
    @Environment(\.dismiss) private var dismiss
    @State private var showAudioImporter = false

    private let presets: [(label: String, value: Double)] = [
        ("80", 80),
        ("105 AE86", 105),
        ("120 高速", 120),
        ("140", 140),
    ]

    var body: some View {
        NavigationStack {
            ZStack {
                MangaTheme.inkBlack.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        // 1. Speed Threshold Section
                        MangaPanel(borderColor: MangaTheme.paperWhite, fillColor: MangaTheme.panelDark) {
                            VStack(alignment: .leading, spacing: 12) {
                                HStack {
                                    Text("预警车速阈值")
                                        .font(.system(size: 16, weight: .black))
                                        .foregroundColor(MangaTheme.paperWhite)
                                    Spacer()
                                    Text("\(Int(speedManager.speedThresholdKmh)) km/h")
                                        .font(.system(size: 20, weight: .black, design: .rounded))
                                        .italic()
                                        .foregroundColor(MangaTheme.truenoRed)
                                }

                                Slider(value: $speedManager.speedThresholdKmh, in: 30...200, step: 1)
                                    .tint(MangaTheme.truenoRed)

                                HStack(spacing: 8) {
                                    ForEach(presets, id: \.value) { preset in
                                        let isSelected = Int(speedManager.speedThresholdKmh) == Int(preset.value)
                                        Button {
                                            speedManager.speedThresholdKmh = preset.value
                                        } label: {
                                            Text(preset.label)
                                                .font(.system(size: 12, weight: .black))
                                                .foregroundColor(isSelected ? MangaTheme.inkBlack : MangaTheme.paperWhite)
                                                .frame(maxWidth: .infinity)
                                                .padding(.vertical, 8)
                                                .background(isSelected ? MangaTheme.paperWhite : MangaTheme.inkBlack)
                                                .overlay(Rectangle().stroke(MangaTheme.paperWhite.opacity(0.6), lineWidth: 1.5))
                                        }
                                    }
                                }
                            }
                            .padding(14)
                        }

                        // 2. Custom Chime Sound Section
                        MangaPanel(borderColor: MangaTheme.paperWhite, fillColor: MangaTheme.panelDark) {
                            VStack(alignment: .leading, spacing: 12) {
                                Text("提示音设置")
                                    .font(.system(size: 16, weight: .black))
                                    .foregroundColor(MangaTheme.paperWhite)

                                HStack {
                                    Text("当前音频：")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(MangaTheme.dimGray)
                                    Text(speedManager.customSoundName ?? "内置 AE86极速提示音声 (ae86_chime.wav)")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(MangaTheme.amberGlow)
                                        .lineLimit(1)
                                }

                                HStack(spacing: 10) {
                                    Button {
                                        showAudioImporter = true
                                    } label: {
                                        HStack {
                                            Image(systemName: "folder.fill")
                                            Text("导入自定义音频")
                                                .font(.system(size: 13, weight: .black))
                                        }
                                        .foregroundColor(MangaTheme.inkBlack)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 11)
                                        .background(MangaTheme.paperWhite)
                                    }

                                    Button {
                                        speedManager.playChimeOnce()
                                    } label: {
                                        HStack {
                                            Image(systemName: "play.fill")
                                            Text("试听")
                                                .font(.system(size: 13, weight: .black))
                                        }
                                        .foregroundColor(MangaTheme.paperWhite)
                                        .padding(.horizontal, 16)
                                        .padding(.vertical, 11)
                                        .background(MangaTheme.truenoRed)
                                    }
                                }

                                if speedManager.customSoundName != nil {
                                    Button {
                                        speedManager.resetToDefaultSound()
                                    } label: {
                                        Text("恢复默认 AE86 叮叮声")
                                            .font(.system(size: 12, weight: .bold))
                                            .foregroundColor(MangaTheme.dimGray)
                                            .underline()
                                    }
                                }

                                Divider().background(MangaTheme.dimGray)

                                // Volume
                                VStack(alignment: .leading, spacing: 4) {
                                    HStack {
                                        Text("提示音量")
                                            .font(.system(size: 13, weight: .bold))
                                            .foregroundColor(MangaTheme.paperWhite)
                                        Spacer()
                                        Text("\(Int(speedManager.chimeVolume * 100))%")
                                            .font(.system(size: 13, weight: .bold, design: .monospaced))
                                            .foregroundColor(MangaTheme.amberGlow)
                                    }
                                    Slider(value: $speedManager.chimeVolume, in: 0.1...1.0, step: 0.05)
                                        .tint(MangaTheme.amberGlow)
                                }

                                // Chime Interval
                                VStack(alignment: .leading, spacing: 4) {
                                    HStack {
                                        Text("叮叮间隔节奏")
                                            .font(.system(size: 13, weight: .bold))
                                            .foregroundColor(MangaTheme.paperWhite)
                                        Spacer()
                                        Text(String(format: "%.2f 秒", speedManager.chimeIntervalSeconds))
                                            .font(.system(size: 13, weight: .bold, design: .monospaced))
                                            .foregroundColor(MangaTheme.amberGlow)
                                    }
                                    Slider(value: $speedManager.chimeIntervalSeconds, in: 0.4...10.0, step: 0.1)
                                        .tint(MangaTheme.amberGlow)
                                }
                            }
                            .padding(14)
                        }

                        // 3. Background Operation Tips
                        MangaPanel(borderColor: MangaTheme.dimGray, fillColor: MangaTheme.panelDark) {
                            VStack(alignment: .leading, spacing: 6) {
                                Text("后台运行说明")
                                    .font(.system(size: 14, weight: .black))
                                    .foregroundColor(MangaTheme.paperWhite)
                                Text("1. 在 iPhone「设置 → 隐私与安全性 → 定位服务 → AE86极速提示音」中选择“始终”，即可在锁屏或切换至高德/百度导航时持续监测车速。")
                                    .font(.system(size: 12))
                                    .foregroundColor(MangaTheme.dimGray)
                                Text("2. 提示音采用混音模式（MixWithOthers），响铃时不会打断车载音乐或导航语音播报。")
                                    .font(.system(size: 12))
                                    .foregroundColor(MangaTheme.dimGray)
                                Text("3. 支持从 iOS「文件」App 导入 mp3 / wav / m4a / caf 格式的自定义提示音。")
                                    .font(.system(size: 12))
                                    .foregroundColor(MangaTheme.dimGray)
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(14)
                        }
                    }
                    .padding(16)
                }
            }
            .navigationTitle("AE86 调校设置")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("完成") {
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .black))
                    .foregroundColor(MangaTheme.paperWhite)
                }
            }
            .fileImporter(
                isPresented: $showAudioImporter,
                allowedContentTypes: [.audio],
                allowsMultipleSelection: false
            ) { result in
                switch result {
                case .success(let urls):
                    if let first = urls.first {
                        speedManager.importCustomSound(from: first)
                    }
                case .failure(let error):
                    speedManager.lastErrorMessage = "选择文件失败: \(error.localizedDescription)"
                }
            }
        }
    }
}
