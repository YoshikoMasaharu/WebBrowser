# Lathyrus Browser

Javaで作った、IE6風のUIのブラウザです。

## スクリーンショット
![Lathyrus Browserのキャプチャ](./images/LathyrusBrowser.png)

## 機能
- タブ
  - 開く
  - 閉じる
- ブックマーク(お気に入り)
  - 追加
  - 削除
  - ブックマークの整理(お気に入りの整理)
- アドレス欄からの検索
- ページのリロード
- バージョン情報の表示
- ステータスメッセージの表示

### お気に入りの保存先
`ユーザーのホームフォルダ/lathyrus-browser/bookmarks.txt`

※起動時に自動で作成されます

## 動作環境
Java25, Windows

## 起動方法
1. リポジトリをクローンする
   
   Mavenのプロジェクトで依存ライブラリは自動で取得されます。
   
   起動するクラスは、com.main.webbrowser.BrowserMainです。
   
2. IDEから起動

- ※初回はChromiumのダウンロード(約100MB)のため時間がかかります
- ※Chromiumをダウンロードすると、プロジェクトのjcef-bundleフォルダに保存されます。

## 既知の制限
- ページにフォーカスがある時、ショートカット(Ctrl + Tで新しいタブを開く)が効きません。
- 動画をフルスクリーンにすると、ディスプレイ全体に広がらず、ページを表示するコンポーネントいっぱいに広がります。
- ブラウジングする上で最低限の機能しか実装していないため、使いづらい場面が多々出てくると思います。

## 使用技術
jcefmaven, JCEF, Chromium, Swing

## 注意
- Microsoftとは無関係で、IE6のデザインに着想を得た学習用のプロジェクトです。
- Claude（AIアシスタント）にアドバイスをもらいながら開発しました。

## ライセンス
MIT License. 詳細は [LICENSE](./LICENSE)を参照してください。

### 使用ライブラリのライセンス
- jcefmaven

https://github.com/jcefmaven/jcefmaven/blob/master/LICENSE

- JCEF

https://github.com/chromiumembedded/java-cef/blob/master/LICENSE.txt

- Chromium

https://chromium.googlesource.com/chromium/src/+/HEAD/LICENSE