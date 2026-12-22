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

    // TODO jflute passportの情報を持つのと回数を分けた方がいい？同じような情報を扱っているからまとめてもいいような気がしているが状態の性質が違うので分けてもいいような。by r.matsumoto (2026/12/22)

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // TODO jflute クラスのコンストラクターの書き方とかに悩みありなのでフォロー (2026/10/22)
    public Ticket(int displayPrice) {
        this.displayPrice = displayPrice;
        selectTicket(displayPrice);
    }

    // 本当はTicketBoothで購入した方がいいかも？今は時間がないのでTicket内で。循環するような書き方になりそうで整理するのに時間かかりそう。
    private void selectTicket(int displayPrice) {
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
        // TODO jflute ここも同日にパークから出て入った分は取り扱いができない判定になっているが、日付がそもそもないのでそこまで考慮する必要はない？
        if (enterableCount <= 0) {
            // log("No Usable Count");
            // throw new Exception("No Usable Count");
        }
        --enterableCount;
        alreadyIn = true;
    }

    // TODO jflute doOutParkにして明示的に呼び出すようにしたが、そもそも何か回数としてカウントして管理した方が良かったりする？ by r.matsumoto (2026/12/22)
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

    // TODO jflute これはなんでgetter,setterで分けているのか。直接値を読み取れない？状態と操作を分けている？
    public int getEnterableCount() {
        return enterableCount;
    }
}
