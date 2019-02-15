"use strict"


        (function () {
            var cssSels = [
                'przyc__back_idle',
                'przyc__text_idle',
                'przyc__back_hovr',
                'przyc__text_hovr',
                'przyc__back_actv',
                'przyc__text_actv'];

            jscolorSetcssParams(cssSels);

            var cssParams = {};

            function jscolorSetcssParams(cssSelectors) {
                if (!cssSelectors)
                    return null;
                for (var sel in cssSelectors)
                    cssParams[sel] = setCssSelector(sel);
            }

            console.log(cssSels[2]);

            function setCssSelector(sel) {
                sel.oldValues = {};
                sel.newValues = {};
                sel.show = 'background-color';
            }
            ;
        })();
