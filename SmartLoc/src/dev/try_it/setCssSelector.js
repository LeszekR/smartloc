"use strict"


        (function () {
            var cssSels = [
                'przyc__back_IDLE',
                'przyc__text_IDLE',
                'przyc__back_HOVR',
                'przyc__text_HOVR',
                'przyc__back_ACTV',
                'przyc__text_ACTV'];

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
