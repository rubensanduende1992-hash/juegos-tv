!(function(t, i) {
  "object" == typeof exports && "object" == typeof module ? module.exports = i() : "function" == typeof define && define.amd ? define("nipplejs", [], i) : "object" == typeof exports ? exports.nipplejs = i() : t.nipplejs = i();
})(window, function() {
  return (function(t) {
    var i = {};
    function e(o) {
      if (i[o]) return i[o].exports;
      var n = i[o] = { i: o, l: false, exports: {} };
      return t[o].call(n.exports, n, n.exports, e), n.l = true, n.exports;
    }
    return e.m = t, e.c = i, e.d = function(t2, i2, o) {
      e.o(t2, i2) || Object.defineProperty(t2, i2, { enumerable: true, get: o });
    }, e.r = function(t2) {
      "undefined" != typeof Symbol && Symbol.toStringTag && Object.defineProperty(t2, Symbol.toStringTag, { value: "Module" }), Object.defineProperty(t2, "__esModule", { value: true });
    }, e.t = function(t2, i2) {
      if (1 & i2 && (t2 = e(t2)), 8 & i2) return t2;
      if (4 & i2 && "object" == typeof t2 && t2 && t2.__esModule) return t2;
      var o = /* @__PURE__ */ Object.create(null);
      if (e.r(o), Object.defineProperty(o, "default", { enumerable: true, value: t2 }), 2 & i2 && "string" != typeof t2) for (var n in t2) e.d(o, n, function(i3) {
        return t2[i3];
      }.bind(null, n));
      return o;
    }, e.n = function(t2) {
      var i2 = t2 && t2.__esModule ? function() {
        return t2.default;
      } : function() {
        return t2;
      };
      return e.d(i2, "a", i2), i2;
    }, e.o = function(t2, i2) {
      return Object.prototype.hasOwnProperty.call(t2, i2);
    }, e.p = "", e(e.s = 0);
  })([function(t, i, e) {
    "use strict";
    e.r(i);
    var o, n = function(t2, i2) {
      var e2 = i2.x - t2.x, o2 = i2.y - t2.y;
      return Math.sqrt(e2 * e2 + o2 * o2);
    }, s = function(t2) {
      return t2 * (Math.PI / 180);
    }, r = function(t2) {
      return t2 * (180 / Math.PI);
    }, d = /* @__PURE__ */ new Map(), a = function(t2) {
      d.has(t2) && clearTimeout(d.get(t2)), d.set(t2, setTimeout(t2, 100));
    }, p = function(t2, i2, e2) {
      for (var o2, n2 = i2.split(/[ ,]+/g), s2 = 0; s2 < n2.length; s2 += 1) o2 = n2[s2], t2.addEventListener ? t2.addEventListener(o2, e2, false) : t2.attachEvent && t2.attachEvent(o2, e2);
    }, c = function(t2, i2, e2) {
      for (var o2, n2 = i2.split(/[ ,]+/g), s2 = 0; s2 < n2.length; s2 += 1) o2 = n2[s2], t2.removeEventListener ? t2.removeEventListener(o2, e2) : t2.detachEvent && t2.detachEvent(o2, e2);
    }, l = function(t2) {
      return t2.preventDefault(), t2.type.match(/^touch/) ? t2.changedTouches : t2;
    }, h = function() {
      return { x: void 0 !== window.pageXOffset ? window.pageXOffset : (document.documentElement || document.body.parentNode || document.body).scrollLeft, y: void 0 !== window.pageYOffset ? window.pageYOffset : (document.documentElement || document.body.parentNode || document.body).scrollTop };
    }, u = function(t2, i2) {
      i2.top || i2.right || i2.bottom || i2.left ? (t2.style.top = i2.top, t2.style.right = i2.right, t2.style.bottom = i2.bottom, t2.style.left = i2.left) : (t2.style.left = i2.x + "px", t2.style.top = i2.y + "px");
    }, f = function(t2, i2, e2) {
      var o2 = y(t2);
      for (var n2 in o2) if (o2.hasOwnProperty(n2)) if ("string" == typeof i2) o2[n2] = i2 + " " + e2;
      else {
        for (var s2 = "", r2 = 0, d2 = i2.length; r2 < d2; r2 += 1) s2 += i2[r2] + " " + e2 + ", ";
        o2[n2] = s2.slice(0, -2);
      }
      return o2;
    }, y = function(t2) {
      var i2 = {};
      i2[t2] = "";
      return ["webkit", "Moz", "o"].forEach(function(e2) {
        i2[e2 + t2.charAt(0).toUpperCase() + t2.slice(1)] = "";
      }), i2;
    }, m = function(t2, i2) {
      for (var e2 in i2) i2.hasOwnProperty(e2) && (t2[e2] = i2[e2]);
      return t2;
    }, v = function(t2, i2) {
      if (t2.length) for (var e2 = 0, o2 = t2.length; e2 < o2; e2 += 1) i2(t2[e2]);
      else i2(t2);
    }, g = !!("ontouchstart" in window), b = !!window.PointerEvent, x = !!window.MSPointerEvent, O = { start: "mousedown", move: "mousemove", end: "mouseup" }, w = {};
    function _() {
    }
    b ? o = { start: "pointerdown", move: "pointermove", end: "pointerup, pointercancel" } : x ? o = { start: "MSPointerDown", move: "MSPointerMove", end: "MSPointerUp" } : g ? (o = { start: "touchstart", move: "touchmove", end: "touchend, touchcancel" }, w = O) : o = O, _.prototype.on = function(t2, i2) {
      var e2, o2 = t2.split(/[ ,]+/g);
      this._handlers_ = this._handlers_ || {};
      for (var n2 = 0; n2 < o2.length; n2 += 1) e2 = o2[n2], this._handlers_[e2] = this._handlers_[e2] || [], this._handlers_[e2].push(i2);
      return this;
    }, _.prototype.off = function(t2, i2) {
      return this._handlers_ = this._handlers_ || {}, void 0 === t2 ? this._handlers_ = {} : void 0 === i2 ? this._handlers_[t2] = null : this._handlers_[t2] && this._handlers_[t2].indexOf(i2) >= 0 && this._handlers_[t2].splice(this._handlers_[t2].indexOf(i2), 1), this;
    }, _.prototype.trigger = function(t2, i2) {
      var e2, o2 = this, n2 = t2.split(/[ ,]+/g);
      o2._handlers_ = o2._handlers_ || {};
      for (var s2 = 0; s2 < n2.length; s2 += 1) e2 = n2[s2], o2._handlers_[e2] && o2._handlers_[e2].length && o2._handlers_[e2].forEach(function(t3) {
        t3.call(o2, { type: e2, target: o2 }, i2);
      });
    }, _.prototype.config = function(t2) {
      this.options = this.defaults || {}, t2 && (this.options = (function(t3, i2) {
        var e2 = {};
        for (var o2 in t3) t3.hasOwnProperty(o2) && i2.hasOwnProperty(o2) ? e2[o2] = i2[o2] : t3.hasOwnProperty(o2) && (e2[o2] = t3[o2]);
        return e2;
      })(this.options, t2));
    }, _.prototype.bindEvt = function(t2, i2) {
      var e2 = this;
      return e2._domHandlers_ = e2._domHandlers_ || {}, e2._domHandlers_[i2] = function() {
        "function" == typeof e2["on" + i2] ? e2["on" + i2].apply(e2, arguments) : console.warn('[WARNING] : Missing "on' + i2 + '" handler.');
      }, p(t2, o[i2], e2._domHandlers_[i2]), w[i2] && p(t2, w[i2], e2._domHandlers_[i2]), e2;
    }, _.prototype.unbindEvt = function(t2, i2) {
      return this._domHandlers_ = this._domHandlers_ || {}, c(t2, o[i2], this._domHandlers_[i2]), w[i2] && c(t2, w[i2], this._domHandlers_[i2]), delete this._domHandlers_[i2], this;
    };
    var T = _;
    function k(t2, i2) {
      return this.identifier = i2.identifier, this.position = i2.position, this.frontPosition = i2.frontPosition, this.collection = t2, this.defaults = { size: 100, threshold: 0.1, color: "white", fadeTime: 250, dataOnly: false, restJoystick: true, restOpacity: 0.5, mode: "dynamic", zone: document.body, lockX: false, lockY: false, shape: "circle" }, this.config(i2), "dynamic" === this.options.mode && (this.options.restOpacity = 0), this.id = k.id, k.id += 1, this.buildEl().stylize(), this.instance = { el: this.ui.el, on: this.on.bind(this), off: this.off.bind(this), show: this.show.bind(this), hide: this.hide.bind(this), add: this.addToDom.bind(this), remove: this.removeFromDom.bind(this), destroy: this.destroy.bind(this), setPosition: this.setPosition.bind(this), resetDirection: this.resetDirection.bind(this), computeDirection: this.computeDirection.bind(this), trigger: this.trigger.bind(this), position: this.position, frontPosition: this.frontPosition, ui: this.ui, identifier: this.identifier, id: this.id, options: this.options }, this.instance;
    }
    k.prototype = new T(), k.constructor = k, k.id = 0, k.prototype.buildEl = function(t2) {
      return this.ui = {}, this.options.dataOnly ? this : (this.ui.el = document.createElement("div"), this.ui.back = document.createElement("div"), this.ui.front = document.createElement("div"), this.ui.el.className = "nipple collection_" + this.collection.id, this.ui.back.className = "back", this.ui.front.className = "front", this.ui.el.setAttribute("id", "nipple_" + this.collection.id + "_" + this.id), this.ui.el.appendChild(this.ui.back), this.ui.el.appendChild(this.ui.front), this);
    }, k.prototype.stylize = function() {
      if (this.options.dataOnly) return this;
      var t2 = this.options.fadeTime + "ms", i2 = (function(t3, i3) {
        var e3 = y(t3);
        for (var o3 in e3) e3.hasOwnProperty(o3) && (e3[o3] = i3);
        return e3;
      })("borderRadius", "50%"), e2 = f("transition", "opacity", t2), o2 = {};
      return o2.el = { position: "absolute", opacity: this.options.restOpacity, display: "block", zIndex: 999 }, o2.back = { position: "absolute", display: "block", width: this.options.size + "px", height: this.options.size + "px", left: 0, marginLeft: -this.options.size / 2 + "px", marginTop: -this.options.size / 2 + "px", background: this.options.color, opacity: ".5" }, o2.front = { width: this.options.size / 2 + "px", height: this.options.size / 2 + "px", position: "absolute", display: "block", left: 0, marginLeft: -this.options.size / 4 + "px", marginTop: -this.options.size / 4 + "px", background: this.options.color, opacity: ".5", transform: "translate(0px, 0px)" }, m(o2.el, e2), "circle" === this.options.shape && m(o2.back, i2), m(o2.front, i2), this.applyStyles(o2), this;
    }, k.prototype.applyStyles = function(t2) {
      for (var i2 in this.ui) if (this.ui.hasOwnProperty(i2)) for (var e2 in t2[i2]) this.ui[i2].style[e2] = t2[i2][e2];
      return this;
    }, k.prototype.addToDom = function() {
      return this.options.dataOnly || document.body.contains(this.ui.el) ? this : (this.options.zone.appendChild(this.ui.el), this);
    }, k.prototype.removeFromDom = function() {
      return this.options.dataOnly || !document.body.contains(this.ui.el) ? this : (this.options.zone.removeChild(this.ui.el), this);
    }, k.prototype.destroy = function() {
      clearTimeout(this.removeTimeout), clearTimeout(this.showTimeout), clearTimeout(this.restTimeout), this.trigger("destroyed", this.instance), this.removeFromDom(), this.off();
    }, k.prototype.show = function(t2) {
      var i2 = this;
      return i2.options.dataOnly ? i2 : (clearTimeout(i2.removeTimeout), clearTimeout(i2.showTimeout), clearTimeout(i2.restTimeout), i2.addToDom(), i2.restCallback(), setTimeout(function() {
        i2.ui.el.style.opacity = 1;
      }, 0), i2.showTimeout = setTimeout(function() {
        i2.trigger("shown", i2.instance), "function" == typeof t2 && t2.call(this);
      }, i2.options.fadeTime), i2);
    }, k.prototype.hide = function(t2) {
      var i2 = this;
      if (i2.options.dataOnly) return i2;
      if (i2.ui.el.style.opacity = i2.options.restOpacity, clearTimeout(i2.removeTimeout), clearTimeout(i2.showTimeout), clearTimeout(i2.restTimeout), i2.removeTimeout = setTimeout(function() {
        var e3 = "dynamic" === i2.options.mode ? "none" : "block";
        i2.ui.el.style.display = e3, "function" == typeof t2 && t2.call(i2), i2.trigger("hidden", i2.instance);
      }, i2.options.fadeTime), i2.options.restJoystick) {
        var e2 = i2.options.restJoystick, o2 = {};
        o2.x = true === e2 || false !== e2.x ? 0 : i2.instance.frontPosition.x, o2.y = true === e2 || false !== e2.y ? 0 : i2.instance.frontPosition.y, i2.setPosition(t2, o2);
      }
      return i2;
    }, k.prototype.setPosition = function(t2, i2) {
      var e2 = this;
      e2.frontPosition = { x: i2.x, y: i2.y };
      var o2 = e2.options.fadeTime + "ms", n2 = {};
      n2.front = f("transition", ["transform"], o2);
      var s2 = { front: {} };
      s2.front = { transform: "translate(" + e2.frontPosition.x + "px," + e2.frontPosition.y + "px)" }, e2.applyStyles(n2), e2.applyStyles(s2), e2.restTimeout = setTimeout(function() {
        "function" == typeof t2 && t2.call(e2), e2.restCallback();
      }, e2.options.fadeTime);
    }, k.prototype.restCallback = function() {
      var t2 = {};
      t2.front = f("transition", "none", ""), this.applyStyles(t2), this.trigger("rested", this.instance);
    }, k.prototype.resetDirection = function() {
      this.direction = { x: false, y: false, angle: false };
    }, k.prototype.computeDirection = function(t2) {
      var i2, e2, o2, n2 = t2.angle.radian, s2 = Math.PI / 4, r2 = Math.PI / 2;
      if (n2 > s2 && n2 < 3 * s2 && !t2.lockX ? i2 = "up" : n2 > -s2 && n2 <= s2 && !t2.lockY ? i2 = "left" : n2 > 3 * -s2 && n2 <= -s2 && !t2.lockX ? i2 = "down" : t2.lockY || (i2 = "right"), t2.lockY || (e2 = n2 > -r2 && n2 < r2 ? "left" : "right"), t2.lockX || (o2 = n2 > 0 ? "up" : "down"), t2.force > this.options.threshold) {
        var d2, a2 = {};
        for (d2 in this.direction) this.direction.hasOwnProperty(d2) && (a2[d2] = this.direction[d2]);
        var p2 = {};
        for (d2 in this.direction = { x: e2, y: o2, angle: i2 }, t2.direction = this.direction, a2) a2[d2] === this.direction[d2] && (p2[d2] = true);
        if (p2.x && p2.y && p2.angle) return t2;
        p2.x && p2.y || this.trigger("plain", t2), p2.x || this.trigger("plain:" + e2, t2), p2.y || this.trigger("plain:" + o2, t2), p2.angle || this.trigger("dir dir:" + i2, t2);
      } else this.resetDirection();
      return t2;
    };
    var P = k;
    function E(t2, i2) {
      this.nipples = [], this.idles = [], this.actives = [], this.ids = [], this.pressureIntervals = {}, this.manager = t2, this.id = E.id, E.id += 1, this.defaults = { zone: document.body, multitouch: false, maxNumberOfNipples: 10, mode: "dynamic", position: { top: 0, left: 0 }, catchDistance: 200, size: 100, threshold: 0.1, color: "white", fadeTime: 250, dataOnly: false, restJoystick: true, restOpacity: 0.5, lockX: false, lockY: false, shape: "circle", dynamicPage: false, follow: false }, this.config(i2), "static" !== this.options.mode && "semi" !== this.options.mode || (this.options.multitouch = false), this.options.multitouch || (this.options.maxNumberOfNipples = 1);
      var e2 = getComputedStyle(this.options.zone.parentElement);
      return e2 && "flex" === e2.display && (this.parentIsFlex = true), this.updateBox(), this.prepareNipples(), this.bindings(), this.begin(), this.nipples;
    }
    E.prototype = new T(), E.constructor = E, E.id = 0, E.prototype.prepareNipples = function() {
      var t2 = this.nipples;
      t2.on = this.on.bind(this), t2.off = this.off.bind(this), t2.options = this.options, t2.destroy = this.destroy.bind(this), t2.ids = this.ids, t2.id = this.id, t2.processOnMove = this.processOnMove.bind(this), t2.processOnEnd = this.processOnEnd.bind(this), t2.get = function(i2) {
        if (void 0 === i2) return t2[0];
        for (var e2 = 0, o2 = t2.length; e2 < o2; e2 += 1) if (t2[e2].identifier === i2) return t2[e2];
        return false;
      };
    }, E.prototype.bindings = function() {
      this.bindEvt(this.options.zone, "start"), this.options.zone.style.touchAction = "none", this.options.zone.style.msTouchAction = "none";
    }, E.prototype.begin = function() {
      var t2 = this.options;
      if ("static" === t2.mode) {
        var i2 = this.createNipple(t2.position, this.manager.getIdentifier());
        i2.add(), this.idles.push(i2);
      }
    }, E.prototype.createNipple = function(t2, i2) {
      var e2 = this.manager.scroll, o2 = {}, n2 = this.options, s2 = this.parentIsFlex ? e2.x : e2.x + this.box.left, r2 = this.parentIsFlex ? e2.y : e2.y + this.box.top;
      if (t2.x && t2.y) o2 = { x: t2.x - s2, y: t2.y - r2 };
      else if (t2.top || t2.right || t2.bottom || t2.left) {
        var d2 = document.createElement("DIV");
        d2.style.display = "hidden", d2.style.top = t2.top, d2.style.right = t2.right, d2.style.bottom = t2.bottom, d2.style.left = t2.left, d2.style.position = "absolute", n2.zone.appendChild(d2);
        var a2 = d2.getBoundingClientRect();
        n2.zone.removeChild(d2), o2 = t2, t2 = { x: a2.left + e2.x, y: a2.top + e2.y };
      }
      var p2 = new P(this, { color: n2.color, size: n2.size, threshold: n2.threshold, fadeTime: n2.fadeTime, dataOnly: n2.dataOnly, restJoystick: n2.restJoystick, restOpacity: n2.restOpacity, mode: n2.mode, identifier: i2, position: t2, zone: n2.zone, frontPosition: { x: 0, y: 0 }, shape: n2.shape });
      return n2.dataOnly || (u(p2.ui.el, o2), u(p2.ui.front, p2.frontPosition)), this.nipples.push(p2), this.trigger("added " + p2.identifier + ":added", p2), this.manager.trigger("added " + p2.identifier + ":added", p2), this.bindNipple(p2), p2;
    }, E.prototype.updateBox = function() {
      this.box = this.options.zone.getBoundingClientRect();
    }, E.prototype.bindNipple = function(t2) {
      var i2, e2 = this, o2 = function(t3, o3) {
        i2 = t3.type + " " + o3.id + ":" + t3.type, e2.trigger(i2, o3);
      };
      t2.on("destroyed", e2.onDestroyed.bind(e2)), t2.on("shown hidden rested dir plain", o2), t2.on("dir:up dir:right dir:down dir:left", o2), t2.on("plain:up plain:right plain:down plain:left", o2);
    }, E.prototype.pressureFn = function(t2, i2, e2) {
      var o2 = this, n2 = 0;
      clearInterval(o2.pressureIntervals[e2]), o2.pressureIntervals[e2] = setInterval(function() {
        var e3 = t2.force || t2.pressure || t2.webkitForce || 0;
        e3 !== n2 && (i2.trigger("pressure", e3), o2.trigger("pressure " + i2.identifier + ":pressure", e3), n2 = e3);
      }.bind(o2), 100);
    }, E.prototype.onstart = function(t2) {
      var i2 = this, e2 = i2.options, o2 = t2;
      t2 = l(t2), i2.updateBox();
      return v(t2, function(n2) {
        i2.actives.length < e2.maxNumberOfNipples ? i2.processOnStart(n2) : o2.type.match(/^touch/) && (Object.keys(i2.manager.ids).forEach(function(e3) {
          if (Object.values(o2.touches).findIndex(function(t3) {
            return t3.identifier === e3;
          }) < 0) {
            var n3 = [t2[0]];
            n3.identifier = e3, i2.processOnEnd(n3);
          }
        }), i2.actives.length < e2.maxNumberOfNipples && i2.processOnStart(n2));
      }), i2.manager.bindDocument(), false;
    }, E.prototype.processOnStart = function(t2) {
      var i2, e2 = this, o2 = e2.options, s2 = e2.manager.getIdentifier(t2), r2 = t2.force || t2.pressure || t2.webkitForce || 0, d2 = { x: t2.pageX, y: t2.pageY }, a2 = e2.getOrCreate(s2, d2);
      a2.identifier !== s2 && e2.manager.removeIdentifier(a2.identifier), a2.identifier = s2;
      var p2 = function(i3) {
        i3.trigger("start", i3), e2.trigger("start " + i3.id + ":start", i3), i3.show(), r2 > 0 && e2.pressureFn(t2, i3, i3.identifier), e2.processOnMove(t2);
      };
      if ((i2 = e2.idles.indexOf(a2)) >= 0 && e2.idles.splice(i2, 1), e2.actives.push(a2), e2.ids.push(a2.identifier), "semi" !== o2.mode) p2(a2);
      else {
        if (!(n(d2, a2.position) <= o2.catchDistance)) return a2.destroy(), void e2.processOnStart(t2);
        p2(a2);
      }
      return a2;
    }, E.prototype.getOrCreate = function(t2, i2) {
      var e2, o2 = this.options;
      return /(semi|static)/.test(o2.mode) ? (e2 = this.idles[0]) ? (this.idles.splice(0, 1), e2) : "semi" === o2.mode ? this.createNipple(i2, t2) : (console.warn("Coudln't find the needed nipple."), false) : e2 = this.createNipple(i2, t2);
    }, E.prototype.processOnMove = function(t2) {
      var i2 = this.options, e2 = this.manager.getIdentifier(t2), o2 = this.nipples.get(e2), d2 = this.manager.scroll;
      if ((function(t3) {
        return isNaN(t3.buttons) ? 0 !== t3.pressure : 0 !== t3.buttons;
      })(t2)) {
        if (!o2) return console.error("Found zombie joystick with ID " + e2), void this.manager.removeIdentifier(e2);
        if (i2.dynamicPage) {
          var a2 = o2.el.getBoundingClientRect();
          o2.position = { x: d2.x + a2.left, y: d2.y + a2.top };
        }
        o2.identifier = e2;
        var p2 = o2.options.size / 2, c2 = { x: t2.pageX, y: t2.pageY };
        i2.lockX && (c2.y = o2.position.y), i2.lockY && (c2.x = o2.position.x);
        var l2, h2, u2, f2, y2, m2, v2, g2, b2, x2, O2 = n(c2, o2.position), w2 = (l2 = c2, h2 = o2.position, u2 = h2.x - l2.x, f2 = h2.y - l2.y, r(Math.atan2(f2, u2))), _2 = s(w2), T2 = O2 / p2, k2 = { distance: O2, position: c2 };
        if ("circle" === o2.options.shape ? (y2 = Math.min(O2, p2), v2 = o2.position, g2 = y2, x2 = { x: 0, y: 0 }, b2 = s(b2 = w2), x2.x = v2.x - g2 * Math.cos(b2), x2.y = v2.y - g2 * Math.sin(b2), m2 = x2) : (m2 = (function(t3, i3, e3) {
          return { x: Math.min(Math.max(t3.x, i3.x - e3), i3.x + e3), y: Math.min(Math.max(t3.y, i3.y - e3), i3.y + e3) };
        })(c2, o2.position, p2), y2 = n(m2, o2.position)), i2.follow) {
          if (O2 > p2) {
            var P2 = c2.x - m2.x, E2 = c2.y - m2.y;
            o2.position.x += P2, o2.position.y += E2, o2.el.style.top = o2.position.y - (this.box.top + d2.y) + "px", o2.el.style.left = o2.position.x - (this.box.left + d2.x) + "px", O2 = n(c2, o2.position);
          }
        } else c2 = m2, O2 = y2;
        var I2 = c2.x - o2.position.x, z2 = c2.y - o2.position.y;
        o2.frontPosition = { x: I2, y: z2 }, i2.dataOnly || (o2.ui.front.style.transform = "translate(" + I2 + "px," + z2 + "px)");
        var D2 = { identifier: o2.identifier, position: c2, force: T2, pressure: t2.force || t2.pressure || t2.webkitForce || 0, distance: O2, angle: { radian: _2, degree: w2 }, vector: { x: I2 / p2, y: -z2 / p2 }, raw: k2, instance: o2, lockX: i2.lockX, lockY: i2.lockY };
        (D2 = o2.computeDirection(D2)).angle = { radian: s(180 - w2), degree: 180 - w2 }, o2.trigger("move", D2), this.trigger("move " + o2.id + ":move", D2);
      } else this.processOnEnd(t2);
    }, E.prototype.processOnEnd = function(t2) {
      var i2 = this, e2 = i2.options, o2 = i2.manager.getIdentifier(t2), n2 = i2.nipples.get(o2), s2 = i2.manager.removeIdentifier(n2.identifier);
      n2 && (e2.dataOnly || n2.hide(function() {
        "dynamic" === e2.mode && (n2.trigger("removed", n2), i2.trigger("removed " + n2.id + ":removed", n2), i2.manager.trigger("removed " + n2.id + ":removed", n2), n2.destroy());
      }), clearInterval(i2.pressureIntervals[n2.identifier]), n2.resetDirection(), n2.trigger("end", n2), i2.trigger("end " + n2.id + ":end", n2), i2.ids.indexOf(n2.identifier) >= 0 && i2.ids.splice(i2.ids.indexOf(n2.identifier), 1), i2.actives.indexOf(n2) >= 0 && i2.actives.splice(i2.actives.indexOf(n2), 1), /(semi|static)/.test(e2.mode) ? i2.idles.push(n2) : i2.nipples.indexOf(n2) >= 0 && i2.nipples.splice(i2.nipples.indexOf(n2), 1), i2.manager.unbindDocument(), /(semi|static)/.test(e2.mode) && (i2.manager.ids[s2.id] = s2.identifier));
    }, E.prototype.onDestroyed = function(t2, i2) {
      this.nipples.indexOf(i2) >= 0 && this.nipples.splice(this.nipples.indexOf(i2), 1), this.actives.indexOf(i2) >= 0 && this.actives.splice(this.actives.indexOf(i2), 1), this.idles.indexOf(i2) >= 0 && this.idles.splice(this.idles.indexOf(i2), 1), this.ids.indexOf(i2.identifier) >= 0 && this.ids.splice(this.ids.indexOf(i2.identifier), 1), this.manager.removeIdentifier(i2.identifier), this.manager.unbindDocument();
    }, E.prototype.destroy = function() {
      for (var t2 in this.unbindEvt(this.options.zone, "start"), this.nipples.forEach(function(t3) {
        t3.destroy();
      }), this.pressureIntervals) this.pressureIntervals.hasOwnProperty(t2) && clearInterval(this.pressureIntervals[t2]);
      this.trigger("destroyed", this.nipples), this.manager.unbindDocument(), this.off();
    };
    var I = E;
    function z(t2) {
      var i2 = this;
      i2.ids = {}, i2.index = 0, i2.collections = [], i2.scroll = h(), i2.config(t2), i2.prepareCollections();
      var e2 = function() {
        var t3;
        i2.collections.forEach(function(e3) {
          e3.forEach(function(e4) {
            t3 = e4.el.getBoundingClientRect(), e4.position = { x: i2.scroll.x + t3.left, y: i2.scroll.y + t3.top };
          });
        });
      };
      p(window, "resize", function() {
        a(e2);
      });
      var o2 = function() {
        i2.scroll = h();
      };
      return p(window, "scroll", function() {
        a(o2);
      }), i2.collections;
    }
    z.prototype = new T(), z.constructor = z, z.prototype.prepareCollections = function() {
      var t2 = this;
      t2.collections.create = t2.create.bind(t2), t2.collections.on = t2.on.bind(t2), t2.collections.off = t2.off.bind(t2), t2.collections.destroy = t2.destroy.bind(t2), t2.collections.get = function(i2) {
        var e2;
        return t2.collections.every(function(t3) {
          return !(e2 = t3.get(i2));
        }), e2;
      };
    }, z.prototype.create = function(t2) {
      return this.createCollection(t2);
    }, z.prototype.createCollection = function(t2) {
      var i2 = new I(this, t2);
      return this.bindCollection(i2), this.collections.push(i2), i2;
    }, z.prototype.bindCollection = function(t2) {
      var i2, e2 = this, o2 = function(t3, o3) {
        i2 = t3.type + " " + o3.id + ":" + t3.type, e2.trigger(i2, o3);
      };
      t2.on("destroyed", e2.onDestroyed.bind(e2)), t2.on("shown hidden rested dir plain", o2), t2.on("dir:up dir:right dir:down dir:left", o2), t2.on("plain:up plain:right plain:down plain:left", o2);
    }, z.prototype.bindDocument = function() {
      this.binded || (this.bindEvt(document, "move").bindEvt(document, "end"), this.binded = true);
    }, z.prototype.unbindDocument = function(t2) {
      Object.keys(this.ids).length && true !== t2 || (this.unbindEvt(document, "move").unbindEvt(document, "end"), this.binded = false);
    }, z.prototype.getIdentifier = function(t2) {
      var i2;
      return t2 ? void 0 === (i2 = void 0 === t2.identifier ? t2.pointerId : t2.identifier) && (i2 = this.latest || 0) : i2 = this.index, void 0 === this.ids[i2] && (this.ids[i2] = this.index, this.index += 1), this.latest = i2, this.ids[i2];
    }, z.prototype.removeIdentifier = function(t2) {
      var i2 = {};
      for (var e2 in this.ids) if (this.ids[e2] === t2) {
        i2.id = e2, i2.identifier = this.ids[e2], delete this.ids[e2];
        break;
      }
      return i2;
    }, z.prototype.onmove = function(t2) {
      return this.onAny("move", t2), false;
    }, z.prototype.onend = function(t2) {
      return this.onAny("end", t2), false;
    }, z.prototype.oncancel = function(t2) {
      return this.onAny("end", t2), false;
    }, z.prototype.onAny = function(t2, i2) {
      var e2, o2 = this, n2 = "processOn" + t2.charAt(0).toUpperCase() + t2.slice(1);
      i2 = l(i2);
      return v(i2, function(t3) {
        e2 = o2.getIdentifier(t3), v(o2.collections, function(t4, i3, e3) {
          e3.ids.indexOf(i3) >= 0 && (e3[n2](t4), t4._found_ = true);
        }.bind(null, t3, e2)), t3._found_ || o2.removeIdentifier(e2);
      }), false;
    }, z.prototype.destroy = function() {
      this.unbindDocument(true), this.ids = {}, this.index = 0, this.collections.forEach(function(t2) {
        t2.destroy();
      }), this.off();
    }, z.prototype.onDestroyed = function(t2, i2) {
      if (this.collections.indexOf(i2) < 0) return false;
      this.collections.splice(this.collections.indexOf(i2), 1);
    };
    var D = new z();
    i.default = { create: function(t2) {
      return D.create(t2);
    }, factory: D };
  }]).default;
});
