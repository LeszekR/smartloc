
//------------------------------------------------------------------------------
//function mergeArrays(left, right,
//        rowIdFieldNames,
//        onNewElement, onDeleteElement, onModifyElement,
//        fillLackingFields, additionalEventArgs) {

function mergeArrays(left, right,
        rowIdFieldNames,
        onNewElement, onDeleteElement, onModifyElement,
        fillLackingFields) {

    // Uzupełnianie pól, dodawanie HTMLa

    var deltaSummary = {
        created: [],
        deleted: [],
        modified: []
    };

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

        if (rowFound) {

            oldData = left[j];
            modifiedFields = [];

            // Przeniesienie pól wiersz, wybierz, znacznik itp
            for (var key in oldData) {
                if (!(key in newData) && fillLackingFields)
                    right[i][key] = oldData[key];

                if (!(key in newData) || newData[key] != oldData[key])
                    modifiedFields[modifiedFields.length] = key;
            }

            if (modifiedFields.length > 0) {
                if (onModifyElement != null)
                    onModifyElement(oldData, j, newData, i, modifiedFields);
//                    onModifyElement(oldData, j, newData, i, modifiedFields, additionalEventArgs);

                deltaSummary.modified[deltaSummary.modified.length] = {
                    oldData: oldData,
                    oldIndex: j,
                    newData: newData,
                    newIndex: i,
                    modifiedFields: modifiedFields,
                };
            }

            left.splice(j, 1);
        } 
        
        else {

            if (onNewElement != null)
                onNewElement(newData, i);
//                onNewElement(newData, i, additionalEventArgs);

            deltaSummary.created[deltaSummary.created.length] = {
                data: newData,
                index: i
            };
        }
    }

    // Usuwanie
    for (var i in left) {

        if (onDeleteElement !== null)
            onDeleteElement(oldData, i);
//            onDeleteElement(oldData, i, additionalEventArgs);

        deltaSummary.deleted[deltaSummary.deleted.length] = {
            data: oldData,
            index: i
        };
    }

    return deltaSummary;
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
function isDeltaEmpty(delta) {

    if (delta === undefined)
        return true;

    if (delta.created.length > 0) {
        return false;
    }
    if (delta.deleted.length > 0) {
        return false;
    }
    if (delta.modified.length > 0) {
        return false;
    }
    return true;
}


////------------------------------------------------------------------------------
//function copyArray(source){
//    var copy = [];
//    for(var i in source)
//        copy[i] = source[i];
//    return copy;
//}
