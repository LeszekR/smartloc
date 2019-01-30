"use strict"


        (function () {
            var cssSels = [
                'przyc_backcolor',
                'przyc_textcolor',
                'przyc_backhover',
                'przyc_texthover',
                'przyc_backactiv',
                'przyc_textactiv'];

            jscolorSetCssParams(cssSels);
            
            var cssParams = {};

            function jscolorSetCssParams(cssSelectors) {
                if (!cssSelectors)
                    return null;
                for (var sel in cssSelectors)
                    cssParams[sel] = setCssSelector(sel);
            }

            console.log(cssSels[2]);

            function setCssSelector(sel) {
                    sel.oldValues = {};
                    sel.newValues = {};
                    sel.show ='background-color';
                };
            }
        })();
