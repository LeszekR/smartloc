"use strict"

 
// Globals controlling colors in css
var cssLinkTemplate;
var cssPlaceholdGlobArray;

// Getting colorArray and cssTemplate from server
getColorArrAndTemplate();
 
// Adding class "jscolor" to all the chosen DOM elements
addJscolorClasses(makeElementArr());
