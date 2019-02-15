"use strict"


//////------------------------------------------------------------------------------
//function refreshData(dataTab, key, getData, compareKeys,
//        onNewElement, onDeleteElement, onModifyElement,
//        fillLackingFields) {
//
//    var oldData = dataTab[key];
//    getData();
//
//    if (oldData === dataTab[key])
//        return false;
//
//    else {
//        mergeArrays(oldData, dataTab[key], compareKeys,
//                onNewElement, onDeleteElement, onModifyElement,
//                fillLackingFields);
//        return true;
//    }
//}


//------------------------------------------------------------------------------
function mergeArrays(
        oldArray, newArray,
        rowIdFieldNames,
        onNewElement, onDeleteElement, onModifyElement,
        fillLackingFields) {

    let arrayChanged, dataChanged, keyAdded, rowAdded;

    // a row may be identified by more than one field
    var idFields = rowIdFieldNames.split(",");
    var rowFound;
    var fieldName;

    // searching for corresponding rows in two sets of data - old and new
    var newData, oldData, i, j, key;

    for (i in newArray) {
        newData = newArray[i];

        rowFound = false;

        // searching rows of new data
        for (j in oldArray) {
            oldData = oldArray[j];

            // checking the first row-identity field
            fieldName = idFields[0];
            if (compareFields(oldData[fieldName], newData[fieldName])) {
                rowFound = true;

                // checking other row-identity fields - if there are any
                for (var k = 1; k < idFields.length; k++) {
                    fieldName = idFields[k];
                    if (!compareFields(oldData[fieldName], newData[fieldName])) {
                        rowFound = false;
                        break;
                    }
                }

                if (rowFound)
                    break;
            }
        }


        // update of data row
        if (rowFound) {

            // transfer of fields: wiersz, wybierz, znacznik, etc.
            for (key in oldData) {
                keyAdded = dataChanged = false;

                if (!(key in newData) && fillLackingFields) {
                    newData[key] = oldData[key];
                    keyAdded = true;
                }
                else if (newData[key] != oldData[key]) {

                    if (dataChanged && onModifyElement !== null)
                        onModifyElement(oldData, newData);
                    
                    dataChanged = true;
                }

                arrayChanged = arrayChanged || dataChanged || keyAdded;
            }
            oldArray.splice(j, 1);
        }


        // creating new row
        else if (onNewElement != null) {
            onNewElement(newData, i);
            arrayChanged = true;
        }
    }


    // deleting of the remaining rows
    arrayChanged = arrayChanged || oldArray.length > 0;
    if (onDeleteElement !== null)
        for (i in oldArray)
            onDeleteElement(oldArray[i], i);

    return arrayChanged;
}

//------------------------------------------------------------------------------
function compareFields(a, b) {
    if (a === undefined && b === undefined)
        return true;
    if (a === undefined || b === undefined)
        return false;
    return a == b
}

//------------------------------------------------------------------------------
function compareArrays(a, b) {
    if (a.length !== b.length)
        return false;

    else
        for (var i = 0; i < a.length; i++) {
            for (var j = 0; j < a[i].length; j++) {
                if (a[i][j] !== b[i][j]) {
                    return false;
                }
            }
        }

    return true;
}