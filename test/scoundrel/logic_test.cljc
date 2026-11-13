(ns scoundrel.logic-test 
  (:require
   [clojure.test :refer [deftest is testing]]
   [scoundrel.logic :as sut]))

(defn filter-deck-by [deck suit]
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
      (is (= [13 [1 2 3 4 5 6 7 8 9 10 11 12 13]]
             (stats clubs))
          "clubs has 13 cards, from 1 to 13")
      (is (= [13 [1 2 3 4 5 6 7 8 9 10 11 12 13]]
             (stats spades))
          "spades has 13 cards, from 1 to 13"))))

(deftest picked-card-test
  (let [hand [{:rank 1 :suit :spades}
              {:rank 4 :suit :hearts}
              {:rank 11 :suit :clubs}
              {:rank 7 :suit :diamonds}]]
    (testing "picking a card removes it from the hand"
      (is (= {:hp 20
              :hand [{:rank 1 :suit :spades}
                     {:rank 11 :suit :clubs}
                     {:rank 7 :suit :diamonds}]}
             (sut/picked-card {:hp 20 :hand hand}
                              {:rank 4 :suit :hearts}))))

    (testing "picking an invalid card keeps the same hand"
      (is (= {:hp 20 :hand hand}
             (sut/picked-card {:hp 20 :hand hand}
                              {:rank 1 :suit :clubs})))))

  (testing "picking a heart card heals the player up to 20 HP"
    (let [cards [{:rank 1 :suit :spades}
                 {:rank 4 :suit :hearts}
                 {:rank 11 :suit :clubs}
                 {:rank 7 :suit :diamonds}]]
      (is (= {:hp 14 :hand [{:rank 1 :suit :spades}
                            {:rank 11 :suit :clubs}
                            {:rank 7 :suit :diamonds}]}
             (sut/picked-card {:hp 10 :hand cards}
                              {:rank 4 :suit :hearts})))
      (is (= {:hp 6 :hand []}
             (sut/picked-card {:hp 1 :hand [{:rank 5 :suit :hearts}]} {:rank 5 :suit :hearts})))
      (is (= {:hp 20 :hand []}
             (sut/picked-card {:hp 17 :hand [{:rank 6 :suit :hearts}]} {:rank 6 :suit :hearts})))))

  (testing "picking a diamond card equips the weapon"
    (is (= {:hp 10 :hand [] :weapon {:rank 7 :suit :diamonds}}
           (sut/picked-card {:hp 10 :hand []}
                            {:rank 7 :suit :diamonds}))
        "if it has no weapon, equips the weapon")
    
    (is (= {:hp 11 :hand [] :weapon {:rank 7 :suit :diamonds}}
           (sut/picked-card {:hp 11 :hand [] :weapon {:rank 1 :suit :diamonds}}
                            {:rank 7 :suit :diamonds}))
        "if there is already a weapon, swaps the weapon")))