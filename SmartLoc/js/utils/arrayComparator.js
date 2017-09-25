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
        oldArray, newArray,
        rowIdFieldNames,
        onNewElement, onDeleteElement, onModifyElement,
        fillLackingFields) {

    var dataChanged;

    // a row may be identified by more than one field
    var idFields = rowIdFieldNames.split(",");
    var rowFound;
    var fieldName;

    // searching for corresponding rows in two sets of data - old and new
    var newData, oldData;

    for (var i in newArray) {
        newData = newArray[i];

        rowFound = false;

        // searching rows of new data
        for (var j in oldArray) {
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
            for (var key in oldData) {
                
                dataChanged = false;

                if (!(key in newData)) {
                    dataChanged = true;
                    if (fillLackingFields) 
                        newData[key] = oldData[key];
                }

//                if (!(key in newData) || newData[key] != oldData[key]) {
                else if (newData[key] != oldData[key])
                    dataChanged = true;

                if (dataChanged && onModifyElement !== null)
//                    onModifyElement(oldData, j, newData, i);
                    onModifyElement(oldData, newData);
            }
            oldArray.splice(j, 1);
        }


        // creating new row
        else if (onNewElement != null)
            onNewElement(newData, i);
    }


    // deleting of the remaining rows
    if (onDeleteElement !== null)
        for (var i in oldArray)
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