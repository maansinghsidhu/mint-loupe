# プライバシーポリシー — MintLoupe

**開発者：** Northfield Software LTD (Maani Singh)  
**登録住所：** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス：** maanindersinghsidhu@gmail.com  
**発効日：** 2026年12月27日

## 1. オフラインファーストアーキテクチャと強制ログインなし
MintLoupeのコア光学ルーペ、シェルドン1-70グレーディング基準、地金溶解計算機、およびローカルRoom標本アルバムは、お使いのデバイス上で100%オフラインで動作します。アカウント登録は不要であり、アプリにはサードパーティの広告SDKが含まれていません。

## 2. カメラの許可
`android.permission.CAMERA` は、ライブマクロルーペフィードを表示し、要求に応じて検査フレームをキャプチャするためだけに排他的に使用されます。オプションのPro AI品種検査を明示的にトリガーしない限り、カメラフレームがアップロードされることはありません。

## 3. オプションのProクラウド機能
- **Firebase AI Logic（Gemini 2.5 Flash）：** *AI品種・ミントマーク確認* を明示的にタップすると、検査フレームと選択されたコインシリーズのパラメータがGemini 2.5 Flashに送信され、構造化されたミントマークと摩耗点の診断が返されます。
- **オプションのGoogleサインインとCloud Firestore同期：** 所有者スコープのセキュリティルールによって保護された、Cloud Firestore（`mint-loupe`）内のテナント分離アカウント（`mint-loupe-vec36`）の下に保存されます。
- **Google Play Billing：** サブスクリプションおよびライフタイム購入は、Google Playによって直接処理されます。

## 4. データ削除と連絡先
アルバムタブ内でいつでもローカル標本の削除、設定でのサインアウト、または `maanindersinghsidhu@gmail.com` へのメール送信による完全なクラウドデータ削除の要求を行うことができます。
