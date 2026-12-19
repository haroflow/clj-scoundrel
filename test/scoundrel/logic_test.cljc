(ns scoundrel.logic-test 
  (:require
   [clojure.test :refer [deftest is testing]]
   [scoundrel.logic :as sut]))

(defn- filter-deck-by [deck suit]
  (filter #(= suit (:suit %)) deck))

(deftest deck-test
  (testing "starting deck properties"
    (is (= 44 (count sut/deck)) "starts with 44 cards")

    (let [hearts (filter-deck-by sut/deck :hearts)
          diamonds (filter-deck-by sut/deck :diamonds)
          clubs (filter-deck-by sut/deck :clubs)
          spades (filter-deck-by sut/deck :spades)
          stats (fn [cards] [(count cards) (sort (map :rank cards))])]
      (is (= [9 [2 3 4 5 6 7 8 9 10]]
             (stats hearts))
          "hearts has 9 cards, from 2 to 10")
      (is (= [9 [2 3 4 5 6 7 8 9 10]]
             (stats diamonds))
          "diamonds has 9 cards, from 2 to 10")
      (is (= [13 [2 3 4 5 6 7 8 9 10 11 12 13 14]]
             (stats clubs))
          "clubs has 13 cards, from 2 to 14")
      (is (= [13 [2 3 4 5 6 7 8 9 10 11 12 13 14]]
             (stats spades))
          "spades has 13 cards, from 2 to 14"))))

;; I feel picked-card is too broad and requires too many parameters making it harder to test and understand.
;; If I had broken it up into smaller pieces as I developed it would be easier to read.
(deftest picked-card-test
  (let [hand [{:rank 1 :suit :spades}
              {:rank 4 :suit :hearts}
              {:rank 11 :suit :clubs}
              {:rank 7 :suit :diamonds}]]
    (testing "picking a card removes it from the hand"
      (is (= {:hand []}
             (-> {:hp 20 :hand hand}
                 (sut/picked-card {:rank 1 :suit :spades})
                 (sut/picked-card {:rank 4 :suit :hearts})
                 (sut/picked-card {:rank 11 :suit :clubs})
                 (sut/picked-card {:rank 7 :suit :diamonds})
                 (select-keys [:hand])))))

    (testing "picking an invalid card keeps the same hand"
      (is (= {:hand hand}
             (-> (sut/picked-card {:hp 20 :hand hand}
                                  {:rank 1 :suit :clubs})
                 (select-keys [:hand])))))
    
    (testing "can't pick cards if dead"
      (is (= {:hp 0 :hand hand}
             (sut/picked-card {:hp 0 :hand hand}
                              {:rank 1 :suit :spades})))))

  (testing "picking a heart card heals the player up to 20 HP"
    (let [cards [{:rank 1 :suit :spades}
                 {:rank 4 :suit :hearts}
                 {:rank 11 :suit :clubs}
                 {:rank 7 :suit :diamonds}]]
      (is (= {:hp 14 :hand [{:rank 1 :suit :spades}
                            {:rank 11 :suit :clubs}
                            {:rank 7 :suit :diamonds}]}
             (-> (sut/picked-card {:hp 10 :hand cards}
                                  {:rank 4 :suit :hearts})
                 (select-keys [:hp :hand]))))
      (is (= {:hp 6 :hand []}
             (-> (sut/picked-card {:hp 1 :hand [{:rank 5 :suit :hearts}]} {:rank 5 :suit :hearts})
                 (select-keys [:hp :hand]))))
      (is (= {:hp 20 :hand []}
             (-> (sut/picked-card {:hp 17 :hand [{:rank 6 :suit :hearts}]} {:rank 6 :suit :hearts})
                 (select-keys [:hp :hand]))))))
  
  (testing "picking a heart card sets the flag :healed-in-room"
    (is (= {:healed-in-room true}
           (-> (sut/picked-card {:hp 10} {:rank 6 :suit :hearts})
               (select-keys [:healed-in-room])))))
  
  (testing "picking a heart card does not heal if :healed-in-room is true"
    (let [heart-card {:rank 6 :suit :hearts}]
      (is (= {:hp 10 :healed-in-room true :hand []}
             (-> (sut/picked-card {:hp 10 :healed-in-room true :hand [heart-card]} heart-card)
                 (select-keys [:hp :healed-in-room :hand]))))))

  (testing "picking a diamond card equips the weapon"
    (is (= {:hp 10
            :weapon {:rank 7 :suit :diamonds}
            :kill-list []}
           (-> (sut/picked-card {:hp 10
                                 :hand []}
                                {:rank 7 :suit :diamonds})
               (select-keys [:hp :weapon :kill-list])))
        "if it has no weapon, equips the weapon")

    (is (= {:weapon {:rank 7 :suit :diamonds}
            :kill-list []
            :hp 10}
           (-> (sut/picked-card {:weapon {:rank 1 :suit :diamonds}
                                 :kill-list [{:rank 10 :suit :clubs}]
                                 :hp 10}
                                {:rank 7 :suit :diamonds})
               (select-keys [:weapon :kill-list :hp])))
        "if there is already a weapon, swaps the weapon, clears kill-list"))

  (testing "picking a clubs/spades card, subtracts card rank from health"
    (is (= {:hp 13}
           (-> (sut/picked-card {:hp 20}
                                {:rank 7 :suit :clubs})
               (select-keys [:hp]))))
    (is (= {:hp 12}
           (-> (sut/picked-card {:hp 20}
                                {:rank 8 :suit :spades})
               (select-keys [:hp]))))
    (is (= {:hp 10}
           (-> {:hp 20}
               (sut/picked-card {:rank 8 :suit :clubs})
               (sut/picked-card {:rank 2 :suit :spades})
               (select-keys [:hp]))))
    (is (= {:hp 12}
           (-> (sut/picked-card {:hp 13}
                                {:rank 1 :suit :spades})
               (select-keys [:hp])))
        "aces count as 1, not 14") ; might change later
    (is (= {:hp 0}
           (-> (sut/picked-card {:hp 1}
                                {:rank 2 :suit :spades})
               (select-keys [:hp])))
        "health doesn't go below zero"))

  (testing "picking a clubs/spades card with weapon, calculates and subtracts remaining damage from health"
    (is (= {:hp 15}
           (-> (sut/picked-card {:hp 15 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 10 :suit :clubs})
               (select-keys [:hp])))
        "weapon with same rank as monster, health remains the same")
    (is (= {:hp 15}
           (-> (sut/picked-card {:hp 15 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 9 :suit :clubs})
               (select-keys [:hp])))
        "weapon rank is higher than monster, health remains the same")
    (is (= {:hp 12}
           (-> (sut/picked-card {:hp 15 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 13 :suit :clubs})
               (select-keys [:hp])))
        "weapon rank is lower than monster, subtracts remaining damage from health")
    (is (= {:hp 0}
           (-> (sut/picked-card {:hp 1 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 13 :suit :clubs})
               (select-keys [:hp])))
        "weapon rank is lower than monster, subtracts remaining damage from health, health doesn't go below zero"))
  
  (testing "picking a clubs/spades card with weapon but fighting barehanded, ignores weapon and subtracts full damage from health"
    (is (= {:hp 5}
           (-> (sut/picked-card {:hp 15 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 10 :suit :clubs}
                                :barehanded)
               (select-keys [:hp]))))
    (is (= {:hp 0}
           (-> (sut/picked-card {:hp 1 :weapon {:rank 10 :suit :diamonds}}
                                {:rank 13 :suit :clubs}
                                :barehanded)
               (select-keys [:hp])))
        "health doesn't go below zero")
    (is (= {:hp 0 :kill-list []}
           (-> (sut/picked-card {:hp 1 :weapon {:rank 10 :suit :diamonds} :kill-list []}
                                {:rank 13 :suit :clubs}
                                :barehanded)
               (select-keys [:hp :kill-list])))
        "card doesn't go to kill-list"))

  (testing "picking a clubs/spades card with weapon, add card to end of kill list"
    (is (= {:kill-list [{:rank 10 :suit :clubs}
                        {:rank 5 :suit :spades}]}
           (-> {:hp 20 :weapon {:rank 10 :suit :diamonds}}
               (sut/picked-card {:rank 10 :suit :clubs})
               (sut/picked-card {:rank 5 :suit :spades})
               (select-keys [:kill-list]))))
    (is (= {:hp 10
            :kill-list [{:rank 10 :suit :clubs}]}
           (-> {:hp 20
                :weapon {:rank 10 :suit :diamonds}
                :kill-list [{:rank 10 :suit :clubs}]}
               (sut/picked-card {:rank 10 :suit :spades})
               (select-keys [:kill-list :hp])))
        "can't attack with weapon if last kill is less than or equal to current card")))

(deftest next-room-test
  (testing "fills hand up to 4 cards from deck, keeps order"
    (is (= {:hp 20
            :hand [:a :b :c :d]
            :deck [:e :f :g]}
           (sut/next-room {:hp 20
                           :hand []
                           :deck [:a :b :c :d :e :f :g]})))
    (is (= {:hp 20
            :hand [:a :b :c :d]
            :deck [:e :f :g]}
           (sut/next-room {:hp 20
                           :hand [:a]
                           :deck [:b :c :d :e :f :g]}))))
  (testing "can't go to next room if hand has more than 1 card"
    (is (= {:hand [:a :b]
            :deck [:c :d :e :f :g]}
           (sut/next-room {:hand [:a :b]
                           :deck [:c :d :e :f :g]}))))
  
  (testing "can't go to next room if :hp is zero"
    (let [state {:hp 0
                 :hand [:a]
                 :deck [:b :c :d]}]
      (is (= state (sut/next-room state)))))
  
  (testing "next room removes :healed-in-room flag"
    (is (nil? (-> (sut/next-room {:hp 20 :healed-in-room true :deck [:a] :hand []})
                  :healed-in-room))))
  
  (testing "next room removes :fled flag"
    (is (nil? (-> (sut/next-room {:hp 20 :fled true :deck [:a] :hand []})
                  :fled)))))

(deftest check-game-state-test
  (testing "game is lost when health reaches zero"
    (is (= :dead (sut/check-game-state {:hp 0}))))
  
  (testing "game is lost when there are no cards left and health is zero"
    (is (= :dead (sut/check-game-state {:hp 0 :deck []}))))
  
  (testing "game is won when there are no cards left on the deck, hand has no cards and health is greater than zero"
    (is (= :win (sut/check-game-state {:hp 1 :deck [] :hand []}))))
  
  (testing "game is won when there are no cards left on the deck, hand has one red card and health is greater than zero"
    (is (= :win (sut/check-game-state {:hp 1 :deck [] :hand [{:rank 1 :suit :hearts}]})))
    (is (= :win (sut/check-game-state {:hp 1 :deck [] :hand [{:rank 1 :suit :diamonds}]}))))
  
  (testing "game is not over when there are no cards left on the deck, hand has one black card and health is greater than zero"
    (is (nil? (sut/check-game-state {:hp 1 :deck [] :hand [{:rank 1 :suit :clubs}]})))
    (is (nil? (sut/check-game-state {:hp 1 :deck [] :hand [{:rank 1 :suit :spades}]}))))
  
  (testing "keep playing if health above zero and cards in hand or deck"
    (is (nil? (sut/check-game-state {:hp 1 :deck [] :hand [:a :b]})))
    (is (nil? (sut/check-game-state {:hp 1 :deck [:a] :hand []})))
    (is (nil? (sut/check-game-state {:hp 1 :deck [:a] :hand [:b]})))))

(deftest can-go-to-next-room?-test
  (testing "hide button if hand has more than 1 card"
    (is (false? (sut/can-go-to-next-room? {:hand [:a :b] :hp 1})))
    (is (false? (sut/can-go-to-next-room? {:hand [:a :b :c] :hp 1})))
    (is (false? (sut/can-go-to-next-room? {:hand [:a :b :c :d] :hp 1}))))
  
  (testing "hide button if dead"
    (is (false? (sut/can-go-to-next-room? {:hp 0 :hand [:a]}))))
  
  (testing "hide button if deck has no cards left"
    (is (false? (sut/can-go-to-next-room? {:hp 20 :hand [:a] :deck []}))))
  
  (testing "show button if hand has zero or 1 card"
    (is (true? (sut/can-go-to-next-room? {:hand [] :hp 1 :deck [:a]})))
    (is (true? (sut/can-go-to-next-room? {:hand [:a] :hp 1 :deck [:b]})))))

(deftest can-flee?-test
  (testing "show flee button if hand has 4 cards"
    (is (true? (sut/can-flee? {:hp 10 :hand [:a :b :c :d]})))
    (is (true? (sut/can-flee? {:hp 20 :hand [:a :b :c :d] :fled false}))))

  (testing "hide flee button if hand has zero or 1 card, or if dead"
    (is (false? (sut/can-flee? {:hand []})))
    (is (false? (sut/can-flee? {:hand [:a]})))
    (is (false? (sut/can-flee? {:hand [:a :b]})))
    (is (false? (sut/can-flee? {:hand [:a :b :c]})))
    (is (false? (sut/can-flee? {:hand [:a :b :c :d] :hp 0}))))
  
  (testing "hide flee button if :fled is true, even if hand has 4 cards"
    (is (false? (sut/can-flee? {:hand [:a :b :c :d] :fled true})))))

(deftest flee-room-test
  (testing "can't flee if hand has less than 4 cards"
    (is (= {:hand [:a :b :c] :deck []}
           (sut/flee-room {:hand [:a :b :c] :deck []}))))
  
  (testing "can't flee if :fled is true"
    (is (= {:hand [:a :b :c :d] :deck [] :fled true}
           (sut/flee-room {:hand [:a :b :c :d] :deck [] :fled true})))) 
  
  (testing "flee should set :fled to true"
    (is (= {:hp 20 :fled true}
           (-> (sut/flee-room {:hp 20 :hand [:a :b :c :d]})
               (select-keys [:hp :fled])))))
  
  (testing "can't flee if :hp is zero"
    (is (= {:hp 0 :hand [:a :b :c :d] :deck []}
           (sut/flee-room {:hp 0 :hand [:a :b :c :d] :deck []}))))
  
  (testing "flee should put the hand cards shuffled on the bottom of deck and deal a new hand"
    (let [after-fleeing (sut/flee-room {:hand [:a :b :c :d]
                                        :deck [:e :f :g :h :i :j :k]
                                        :hp 20})]
      (is (= [:e :f :g :h]
             (:hand after-fleeing))
          "fills hand with 4 top cards from deck")
      (is (= [:i :j :k]
             (take 3 (:deck after-fleeing)))
          "keeps existing bottom deck cards intact")
      (is (= #{:a :b :c :d}
             (set (drop 3 (:deck after-fleeing))))
          "hand cards are shuffled then added to the bottom of the deck")))
  
  (testing "flee when deck has one card"
    (let [after-fleeing (sut/flee-room {:hand [:a :b :c :d]
                                        :deck [:e]
                                        :hp 20})]
      (is (= [:e] (take 1 (:hand after-fleeing))))
      (is (= 4 (count (:hand after-fleeing))))
      (is (= 1 (count (:deck after-fleeing)))))))

(deftest can-pick-card?-test
  (testing "can't pick the last card of the hand if there are cards left"
    (is (false? (sut/can-pick-card? {:hand [:a] :deck [:b]}))))
  
  (testing "can pick if hand has more than one card"
    (is (true? (sut/can-pick-card? {:hand [:a :b]})))
    (is (true? (sut/can-pick-card? {:hand [:a :b :c]})))
    (is (true? (sut/can-pick-card? {:hand [:a :b :c :d]}))))
  
  (testing "can pick if hand has one black card and there are no other cards left"
    (is (true? (sut/can-pick-card? {:hand [{:rank 1 :suit :spades}] :deck []})))
    (is (true? (sut/can-pick-card? {:hand [{:rank 1 :suit :clubs}] :deck []})))))