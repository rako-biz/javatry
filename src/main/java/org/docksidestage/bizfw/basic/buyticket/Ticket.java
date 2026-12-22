/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

/**
 * 購入者の行動をTicketを介して状態の操作クラス // 日本語がおかしいような？
 * @author jflute
 * @author r.matsumoto
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private final int displayPrice; // written on ticket, park guest can watch this
    private boolean alreadyIn; // true means this ticket is unavailable
    private int enterableCount;

    // done jflute passportの情報を持つのと回数を分けた方がいい？同じような情報を扱っているからまとめてもいいような気がしているが状態の性質が違うので分けてもいいような。by r.matsumoto (2026/12/22)

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // done jflute クラスのコンストラクターの書き方とかに悩みありなのでフォロー (2026/10/22)
    // #1on1: コンストラクターもメソッドみたいなものなので、引数は自由。 (2026/12/22)
    // TODO matsumoto なので、足りない情報(ticketMaxDays)があるのであれば、もらっちゃえば良い。 by jflute (2026/12/22)
    public Ticket(int displayPrice) {
        this.displayPrice = displayPrice;
        selectTicket(displayPrice);
    }

    // 本当はTicketBoothで購入した方がいいかも？今は時間がないのでTicket内で。循環するような書き方になりそうで整理するのに時間かかりそう。
    // #1on1: $パスポート情報(1日？2日？)をfinalで定義した方がいいかも!? (2026/12/22)
    // enterableCountは「残り日数」という概念だけど、
    // 初期値は「パスポートで定義されている固定の日数」。
    private void selectTicket(int displayPrice) {
        // TODO matsumoto 金額が似てる新しいチケットが追加されたときに破綻しないようにしたい by jflute (2026/12/22)
        // twoDayの金額に達していないチケットが必ずしかも1日とは限らないかも!?
        if (displayPrice < TicketBooth.ONE_DAY_PRICE) {
            throw new TicketBooth.TicketShortMoneyException("Short money: " + displayPrice);
        }else if (displayPrice <= TicketBooth.TWO_DAY_PRICE) { // うーん。ここは先に例外をガードした方がいいかも？数直線で考えたらこの順番でいいような...
            this.enterableCount = 1;
        }else {
            this.enterableCount = 2;
        }
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    public void doInPark() {
        if (alreadyIn) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
        // done jflute ここも同日にパークから出て入った分は取り扱いができない判定になっているが、日付がそもそもないのでそこまで考慮する必要はない？
        // #1on1: outのニュアンスが、一時退園なのか？もう完全退園なのか？同日だったら一時退園とかなのか？ (2026/12/22)
        // そのへんの業務仕様次第かなと。同日だったら一時退園を実現するためには日付は必要になる。
        // まあ、他の課題が全部終わってから余裕があったらチャレンジしてみるくらいで良いと思います。
        if (enterableCount <= 0) {
            // log("No Usable Count");
            // throw new Exception("No Usable Count");
        }
        --enterableCount;
        alreadyIn = true;
    }

    // done jflute doOutParkにして明示的に呼び出すようにしたが、そもそも何か回数としてカウントして管理した方が良かったりする？ by r.matsumoto (2026/12/22)
    // #1on1: doOutPark()とalreadyInの整合性は合ってる (2026/12/22)
    public void doOutPark() {
        if (!alreadyIn) {
            throw new IllegalStateException("Yet in park by this ticket: displayedPrice=" + displayPrice);
        }
        alreadyIn = false;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public boolean isAlreadyIn() {
        return alreadyIn;
    }

    // done jflute これはなんでgetter,setterで分けているのか。直接値を読み取れない？状態と操作を分けている？
    // #1on1: 内部の変数を外部の人に直接使われると、予期せぬ変更をされてしまう可能性がある (2026/12/22)
    // 例えば、enterableCountを意味もなく1減らすとかされたらへんてこりんになる。
    // それをさせないように、enterableCountをprivateにして...
    // かつ、この場合setterを用意していないので外部の人はenterableCountを更新できない。
    // こういった読み取り専用の項目にするためには、可変のpublic変数だとできない。
    //
    // 一方で、プリミティブのfinal変数だったら、getter方式じゃなくてもほとんど問題ない。
    // ただ、getしたときに何か記録するとかの非機能要件の処理を挟み込みたい時は、やはりgetter。
    // やはりフィルター掛けるとか、getterをかぶせてることでできることがある。
    // いまなくても、将来突然それがやりたくなることもある。
    // 
    // 一律でprivateフィールドに対してgetter(or setter)が慣習。
    //
    // 一方で一方で、フレームワークによっては、もうまずまずfilterとかもしないでしょう場面、
    // においてpublicフィールドを積極利用するやり方もある。
    public int getEnterableCount() {
        return enterableCount;
    }
}
