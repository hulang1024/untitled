(def clock-border 30)
(def clock-diameter (min 400 (- js/document.body.offsetWidth 40)))
(def clock-radius (/ clock-diameter 2))
(def seconds-radius (- clock-radius clock-border))
(def minutes-radius (- seconds-radius 30))
(def hours-radius   (- minutes-radius 50))

(defn circle-point [r turns]
  (let [rad (* js/Math.PI 2 turns)
        x (* (js/Math.sin rad) (+ r)) 
        y (* (js/Math.cos rad) (- r))]
    [x y]))

(defn time->turns [unit [h m s ms]]
  (case unit
    :h (/ (+ (* (mod h 12) 60) m) 720)
    :m (/ (+ (* m 60) s) 3600)
    :s (/ (+ (* s 1000) ms) 60000)))

(defn get-now-time []
  (let [now (js/Date.)
        h (.getHours now)
        m (.getMinutes now)
        s (.getSeconds now)
        ms (.getMilliseconds now)]
    [h m s ms]))

(defn draw-clock-bg! [ctx]
  (let [[x0 y0] [clock-radius clock-radius]]
    (.noStroke ctx)
    (.fill ctx "#f47a9e")
    (.circle ctx x0 y0 clock-diameter)
    (.fill ctx "#ed225d")
    (.circle ctx x0 y0 (- clock-diameter clock-border))
    (.fill ctx "#f47a9e")
    (.textSize ctx 40)
    (.text ctx "λ" (- x0 10) (+ y0 14))
    (.fill ctx "#ffffff")
    (dotimes [t 60]
      (let [[x y] (map + [x0 y0] (circle-point seconds-radius (/ t 60)))
            d (if (zero? (mod t 5)) 6 3)]
        (.circle ctx x y d)))))

(defn draw-hand! [ctx w r t]
  (.strokeWeight ctx w)
  (.stroke ctx "#ffffff")
  (let [[x0 y0] [clock-radius clock-radius]
        [x1 y1] (map + [x0 y0] (circle-point r t))]
    (.line ctx x0 y0 x1 y1)))

(defn setup! [ctx]
  (.createCanvas ctx clock-diameter clock-diameter))

(defn draw! [ctx]
  (let [t (get-now-time)]
    (draw-clock-bg! ctx)
    (draw-hand! ctx 7 hours-radius   (time->turns :h t))
    (draw-hand! ctx 4 minutes-radius (time->turns :m t))
    (draw-hand! ctx 2 seconds-radius (time->turns :s t))))

(js/p5.
  (fn [p]
    (set! (.-setup p) #(setup! p))
    (set! (.-draw p)  #(draw! p))))
