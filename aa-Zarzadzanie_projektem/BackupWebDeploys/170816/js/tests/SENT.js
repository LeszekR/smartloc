var timeCounter = {
    counter: 1800,
    intervalId: null,
    counterLabel: $("#sessionExpiration"),
    sessionWarning: 300,
    sessionTimeoutWarning: 1740,
    synchroInterval: 7,
    sessionTimeout: 1800,
    update: function () {
        timeCounter.counter--;
        var b = Math.floor(timeCounter.counter / 60);
        var a = timeCounter.counter - 60 * b;
        b = ((b < 10) ? "0" : "") + b;
        a = ((a < 10) ? "0" : "") + a;
        timeCounter.counterLabel.html(b + " : " + a);
        if (timeCounter.counter < timeCounter.sessionTimeoutWarning) {
            if (timeCounter.counter % timeCounter.synchroInterval == 0) {
                timeCounter.synchronizeTimer()
            }
        }
        if (timeCounter.counter < timeCounter.sessionWarning) {
            $(".popup-alert-notice").contents().filter(function () {
                return this.nodeType == 3
            }).each(function () {
                if (this.textContent.indexOf("o kolejną/e 29 minutę/y") > -1) {
                    this.textContent = this.textContent.replace("o kolejną/e 29 minutę/y", "do 30 minut")
                }
                else {
                    if (this.textContent.indexOf("another 29 minute(s)") > -1) {
                        this.textContent = this.textContent.replace("another 29 minute(s)", "to 30 minutes")
                    }
                }
            });
            timeCounter.synchroInterval = 1;
            $(".popup-alert-notice").show();
            $(".submit.popup-alert-close").click(function () {
                $(".popup-alert-notice").hide();
                timeCounter.synchroInterval = 7;
                timeCounter.counter = timeCounter.sessionTimeout
            })
        }
        if (timeCounter.counter === 0) {
            clearInterval(timeCounter.intervalId)
        }
    },
    synchronizeTimer: function () {
        var liferay_timeout = $(".countdown-timer").html();
        if (liferay_timeout == undefined) {
            return
        }
        var splitted = liferay_timeout.split(":");
        var liferay_counter = 60 * eval(splitted[1]) + eval(splitted[2]);
        var diff = timeCounter.counter - liferay_counter;
        if (timeCounter.synchroInterval == 1) {
            timeCounter.counter = liferay_counter;
            return
        }
        if (diff > 0 && diff < timeCounter.synchroInterval) {
            timeCounter.counter -= 2
        }
        else {
            if (diff > timeCounter.synchroInterval) {
                timeCounter.counter -= timeCounter.synchroInterval
            }
        }
        if (diff < 0) {
            timeCounter.counter = liferay_counter
        }
    }};

var userCtx = {
    showSiscInput: function () {
        var d = '<p style="margin-bottom: 10px;">\n			ID SISC: <input id="idSiscInput" type="text" name="idSisc" />\n			</p>';
        var a = '<div id="layerBtnContener" style="display: inline-block;"><button class="btn btn-default" onclick="userCtx.getList(true); return false;">' + layer.getLabel("confirm") + "</button></div>";
        var c = '<button class="btn btn-default" onclick="layer.hide(); ">' + layer.getLabel("cancel") + "</button>";
        var b = [a, c];
        layer.hideTitle(false);
        layer.set(d, null, msgCtxLayerTitle, b)
    },
    getList: function (d) {
        var b = $("#idSiscInput").val();
        if (d && b !== null) {
            var e = $("#layerBtnContener");
            var a = '<img src="' + loaderURL + '" style="vertical-align: middle;" />';
            e.html(a)
        }
        $("#contextBtnSpace").width($("#contextBtnSpace").width());
        var e = $("#contextBtnSpace");
        var c = e.html();
        var a = '<img src="' + loaderURL + '" style="vertical-align: middle;" />';
        e.html(a);
        $.ajax({url: getCtxListURL, type: "post", data: {idSisc: b}, dataType: "json", success: function (h) {
                var l = '<p style="margin-bottom: 10px;">' + msgCtxLayerCustomsId + ": <span id='ctxSiscId'>" + h.siscId + "<span></p>";
                l += '<p id="firstSelectContener">' + msgCtxLayerFirstConnection + ":</p>";
                l += '<p><select id="ctxSelect1" onchange="userCtx.getSecList(this.options[this.selectedIndex].value, \'true\');" style="width: 435px; margin-top: 5px;">\n        					<option value="" selected="selected">' + ctxOptionOwn + "</option>";
                var m = h.subjectList;
                for (var g in m) {
                    if (m.hasOwnProperty(g)) {
                        l += '<option value="' + g + '">' + m[g] + " " + g + "</option>"
                    }
                }
                l += "</select>";
                l += '<script type="text/javascript">$("#ctxSelect1").chosen({width: "435px"});$("#ctxSelect1_chosen").css("z-index", "3000");$("#ctxSelect1_chosen").css("position", "fixed");<\/script></p>';
                l += '<div id="secSelectContenerLoader"></div>';
                l += '<div id="secSelectContener"></div>';
                l += '<div style="margin-bottom: 10px;"></div>';
                var f = '<div id="layerBtnContener" style="display: inline-block;"><button class="btn btn-default" onclick="userCtx.set(); return false;">' + layer.getLabel("confirm") + "</button></div>";
                var k = '<button class="btn btn-default" onclick="layer.hide(); ">' + layer.getLabel("cancel") + "</button>";
                var j = [f, k];
                layer.setParams(null, null, 200);
                layer.hideTitle(false);
                layer.set(l, null, msgCtxLayerTitle, j);
                var i = $("#layerSliderContent");
                if (!i.hasClass("fixedSlider")) {
                    i.addClass("fixedSlider")
                }
                e.html(c)
            }, error: function (g) {
                var j = "<p>" + g.responseText + "</p>";
                var h = null;
                if (d && g.responseText === errorCtxEmpty) {
                    j += '<p style="margin: 10px 0 10px 0;">\n					ID SISC: <input id="idSiscInput" type="text" name="idSisc" ';
                    if (b !== null) {
                        j += ' value="' + b + '"'
                    }
                    j += "/></p>";
                    var f = '<div id="layerBtnContener" style="display: inline-block;"><button class="btn btn-default" onclick="userCtx.getList(true); return false;">' + layer.getLabel("confirm") + "</button></div>";
                    var i = '<button class="btn btn-default" onclick="layer.hide(); ">' + layer.getLabel("close") + "</button>";
                    h = [f, i]
                }
                e.html(c);
                layer.hideTitle(false);
                layer.set(j, "error", msgError, h)
            }})
    }, getSecList: function (b, d, e, c) {
        if (b === "") {
            $("#secSelectContenerLoader").html("");
            $("#secSelectContener").html("");
            return
        }
        if (d == "true") {
            var a = '<img src="' + loaderURL + '" style="vertical-align: middle;" />';
            $("#secSelectContenerLoader").css("margin-top", "42px").html(msgLoading + " " + a);
            $("#secSelectContener").html("")
        }
        $.ajax({url: getCtxSecListURL, type: "post", dataType: "json", data: {subjectSiscId: b, start: e, page: c}, success: function (f) {
                var h = f.loading;
                c = f.page;
                e = f.start;
                var g = f.subjectSecList;
                if (d == "true") {
                    userCtx.initCtxSelect2(g)
                }
                else {
                    userCtx.updateCtxSelect2(g)
                }
                if (h == "true") {
                    userCtx.getSecList(b, "false", e, c)
                }
                else {
                    $("#secSelectContenerLoader").html("")
                }
            }, error: function (f) {
                if (f.responseText !== "emptySecCtx") {
                    $("#secSelectContener").html(msgError + ": " + f.responseText)
                }
                else {
                    $("#secSelectContener").html("")
                }
                $("#secSelectContenerLoader").html("")
            }})
    }, initCtxSelect2: function (c) {
        var d = $("#secSelectContener");
        var b = "<p>" + msgCtxLayerSecondConnection + ":</p>";
        b += '<select id="ctxSelect2" style="width: 435px; margin-top: 5px;">';
        b += '<option value="" selected="selected">' + msgCtxEmpty + "</option>";
        for (var a in c) {
            if (c.hasOwnProperty(a)) {
                b += '<option value="' + a + '">' + c[a] + " " + a + "</option>"
            }
        }
        b += "</select>";
        b += '<script type="text/javascript">$("#ctxSelect2").chosen({no_results_text: "Brak wyników!", search_contains: true, width: "435px"});$("#ctxSelect2_chosen").css("z-index", "2000");$("#ctxSelect2_chosen").css("position", "fixed");<\/script>';
        d.html(b)
    }, updateCtxSelect2: function (d) {
        for (var b in d) {
            if (d.hasOwnProperty(b)) {
                $("#ctxSelect2").append($("<option>", {value: b, text: d[b] + " " + b}))
            }
        }
        var a = $("#ctxSelect2_chosen").find("ul.chosen-results").scrollTop();
        var c = $("#ctxSelect2_chosen").find("input").val();
        $("#ctxSelect2").trigger("chosen:updated");
        if (c != "") {
            $("#ctxSelect2_chosen").find("input").val(c);
            $("#ctxSelect2_chosen").find("input").keyup()
        }
        $("#ctxSelect2_chosen").find("ul.chosen-results").scrollTop(a)
    }, set: function () {
        var a = $("#layerBtnContener");
        var f = a.html();
        var h = '<img src="' + loaderURL + '" style="vertical-align: middle;" />';
        a.html(h);
        var j = $("#ctxSelect1");
        var b = j.val();
        var i = j.find("option:selected").text();
        var c = $("#ctxSelect2");
        var e = c.val();
        var g = c.find("option:selected").text();
        var d = $("#ctxSiscId").text();
        $.ajax({
            url: setCtxURL, type: "post",
            dataType: "text",
            data: {firstCtxKey: b, firstCtxValue: i, secCtxKey: e, secCtxValue: g, idSisc: d},
            success: function (l) {
                if (l === "true") {
                    var k = "";
                    if (b !== null && b !== "") {
                        k += i;
                        if (g !== null && g !== "") {
                            if ($("#contextNameTwo").length) {
                                $("#contextNameTwo").text("(" + g + ")")
                            }
                            else {
                                $("#contextName").append('<div id="contextNameTwo" style="text-overflow: ellipsis; max-width: 50%; white-space: nowrap; overflow:hidden;  vertical-align: middle;display: inline-block;">(' + g + ")</div>")
                            }
                        }
                    }
                    else {
                        if ($("#contextNameTwo").length) {
                            $("#contextNameTwo").remove()
                        }
                        k += ctxOptionOwn
                    }
                    $("#contextNameOne").text(k);
                    var m = '<button class="btn btn-default" onclick="userCtx.redirect(); ">' + layer.getLabel("close") + "</button>";
                    buttons = [m];
                    layer.hideTitle(false);
                    layer.set(alertCtxSet, "alert", msgCtxLayerTitle, buttons)
                }
                else {
                    if (l === "pdrError") {
                        layer.hideTitle(false);
                        layer.set(errorPdrConnection, "error", msgError)
                    }
                    else {
                        layer.hideTitle(false);
                        layer.set(errorCtxSet, "error", msgError)
                    }
                }
                a.html(f)
            }})
    }, redirect: function () {
        var c = location.href.split("/");
        var d = c[0];
        var b = c[2];
        var a = d + "//" + b;
        if (doAsUserId != "") {
            a = a + doAsUserId
        }
        location.href = a
    }};
$(document).ready(function () {
    $("#notification").hide();
    Object.defineProperty(document, "title", {enumerable: false, configurable: false, writable: false, value: document.title});
    timeCounter.intervalId = setInterval(timeCounter.update, 1000);
    var c = $(".journal-content-article img:first");
    if (firstLogin === "firstLogin") {
        var b = location.href.split("/")[0] + "//" + location.href.split("/")[2] + "/" + portletContextURLPart + "/user-settings";
        var a = "<a href='" + b + "'>" + here + "</a>";
        var e = msgAfterFirstLogin1 + a + msgAfterFirstLogin2;
        var c = $(".journal-content-article img");
        if (c.length) {
            var d = '<button class="btn btn-default" onclick="layer.hide(); ">' + layer.getLabel("close") + "</button>";
            buttons = [d];
            layer.hideTitle(false);
            layer.set(e, "alert", msgAfterFirstLoginTitle, buttons);
            $.ajax({url: removeFirstLoginURL, type: "post", dataType: "text", success: function (f) {}})
        }
    }
    $("#contextName").mouseover(function () {
        $("#ctxInfo").show()
    });
    $("#header").mouseleave(function () {
        $("#ctxInfo").hide()
    })
});
var checkNotification = function (b, d) {
    var c = null;
    var a = function (e, g) {
        var f = "/seap_orb_submit/orbSubmit?uuid=" + e + "&language=" + g;
        $.ajax({type: "GET", url: f, dataType: "json", cache: false, success: function (j) {
                var i = "";
                var h = false;
                if ("failedForms" in j) {
                    h = true;
                    i += "<strong>" + j.failureMessage + "</strong><br/>";
                    $.each(j.failedForms, function (l, m) {
                        i += "<br/>" + m.name + "</a><br/><small>" + m.message + "</small>"
                    });
                    i += "<br/>"
                }
                if ("successForms" in j) {
                    h = true;
                    if ("failedForms" in j) {
                        i += "<hr/>"
                    }
                    i += "<strong>" + j.successMessage + "</strong><br/>";
                    $.each(j.successForms, function (l, m) {
                        var n = m.link;
                        if (doAsUserId != "") {
                            n += doAsUserId.replace("?", "&")
                        }
                        i += "<br/><a href='" + n + "'>" + m.name + "</a>"
                    })
                }
                if (h) {
                    var k = $("#notification");
                    $("#notification").show();
                    $("#notification").addClass("alert-" + j.type);
                    document.notificationCloseUrl = j.clearUrl;
                    if (k.is(":visible")) {
                        k.find("#notification_message").html(i)
                    }
                    else {
                        $("#notification").show();
                        k.find("#notification_message").html(i)
                    }
                }
            }});
        return false
    };
    a(b, d);
    setInterval(function () {
        a(b, d)
    }, 30000)
};
var notificationHide = function () {
    $.ajax({
        type: "GET", 
        cache: false, 
        url: document.notificationCloseUrl, 
        success: function (a) {
            $("#notification").slideUp("slow")
        }})
};