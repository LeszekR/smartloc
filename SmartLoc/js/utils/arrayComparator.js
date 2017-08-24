////------------------------------------------------------------------------------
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
        left, right,
        rowIdFieldNames,
        onNewElement, onDeleteElement, onModifyElement,
        fillLackingFields) {

    var dataChanged = false;

    // a row may be identified by more than one field
    var idFields = rowIdFieldNames.split(",");
    var rowFound;
    var fieldName;

    // searching for corresponding rows in two sets of data - old and new
    for (var i in right) {

        rowFound = false;
        var newData = right[i];
        var oldData = null;

        // searching rows of new data
        for (var j in left) {

            // checking the first row-identity field
            fieldName = idFields[0];
            if (compareFields(left[j][fieldName], newData[fieldName])) {
                rowFound = true;

                // checking other row-identity fields
                for (var k = 1; k < idFields.length; k++) {
                    fieldName = idFields[k];
                    if (!compareFields(left[j][fieldName], newData[fieldName])) {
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

            oldData = left[j];

            // transfer of fields: wiersz, wybierz, znacznik, etc.
            for (var key in oldData) {
                if (!(key in newData) && fillLackingFields)
                    right[i][key] = oldData[key];

                if (!(key in newData) || newData[key] != oldData[key]) {
                    dataChanged = true;
                    if (onModifyElement != null)
                        onModifyElement(oldData, j, newData, i);
                }
            }
            left.splice(j, 1);
        }


        // creating new row
        else if (onNewElement != null)
            onNewElement(newData, i);
    }


    // deleting of the remaining rows
    if (onDeleteElement !== null)
        for (var i in left)
            onDeleteElement(oldData, i);

    return dataChanged;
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