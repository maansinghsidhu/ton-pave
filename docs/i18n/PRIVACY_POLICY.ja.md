# プライバシーポリシー — TonPave

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** maanindersinghsidhu@gmail.com

## 1. ローカルファーストデータ保存
TonPaveは、ドライブウェイ見積り、プラント混合物プリセット、施工業者プロフィール設定を、Android RoomおよびDataStoreを使用してデバイス上にローカル保存します。コアとなるアスファルト、砕石、運搬計算は、アカウントなしで100%オフラインで実行されます。

## 2. オプションのクラウド同期とGoogleサインイン
設定画面でGoogleサインインを選択した場合、TonPaveは保存された舗装見積りをデバイス間で同期するためだけに、Firebase認証（Identity Platformテナント `ton-pave-kgnan`）およびCloud Firestore (`ton-pave`) を使用します。データは認証されたユーザーIDに厳格にスコープされます。

## 3. オプションのAI計量伝票スキャナー
Androidフォトピッカーを通じてプラント計量伝票やドライブウェイのスケッチを解析するために写真を選択した場合、選択された画像は混合物密度、プラント単価、寸法を抽出するためだけにFirebase AI Logic (`gemini-2.5-flash`) に送信されます。バックグラウンドストレージやカメラの権限は一切要求されません。

## 4. サブスクリプションと課金
アプリ内購入およびサブスクリプション (`tonpave_pro_monthly`, `tonpave_pro_yearly`, `tonpave_pro_lifetime`) はGoogle Play Billingにより安全に処理されます。支払いカード情報は収集・保存されません。

## 5. データ削除
アプリ内でいつでも保存済み見積りを削除できるほか、`maanindersinghsidhu@gmail.com` にメールをお送りいただくことでクラウド同期されたレコードの削除をリクエストできます。