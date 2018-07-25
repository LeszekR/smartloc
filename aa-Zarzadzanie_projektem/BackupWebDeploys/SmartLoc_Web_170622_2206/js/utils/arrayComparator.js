
//------------------------------------------------------------------------------
function mergeArrays(left, right, 
                    rowIdFieldName, 
                    onNewElement, onDeleteElement, onModifyElement, 
                    fillLackingFields, additionalEventArgs){
    
    // Uzupełnianie pól, dodawanie HTMLa
    
	var deltaSummary = {
		created: [],
		deleted: [],
		modified: []
	};
    
    for(var i in right){
		var newData = right[i];
		var oldData = null;
		
		for(var j in left){
			if (left[j][rowIdFieldName] == newData[rowIdFieldName]){
				oldData = left[j];
				break;
			}			
		}
	
		if (oldData != null){
			modifiedFields = [];
			
			for(var key in oldData){ // Przeniesienie pól wiersz, wybierz, znacznik itp
				if (!(key in newData) && fillLackingFields){
					right[i][key] = oldData[key];
				}
				if (!(key in newData) || newData[key] != oldData[key]){
					modifiedFields[modifiedFields.length] = key;
				}
			}
			
			if (modifiedFields.length > 0){
				if (onModifyElement != null){
					onModifyElement(oldData, j, newData, i, modifiedFields, additionalEventArgs);
				}
				deltaSummary.modified[deltaSummary.modified.length] = {
					oldData: oldData,
					oldIndex: j,
					newData: newData,
					newIndex: i,
					modifiedFields: modifiedFields,
				};
			}
		}
		else {
			if (onNewElement != null){
				onNewElement(newData, i, additionalEventArgs);
			}
			deltaSummary.created[deltaSummary.created.length] = {
				data: newData,
				index: i
			};
		}
	}
	
	// Usuwanie
	for(var i in left){
		var oldData = left[i];
		var newData = null;
		
		for(var j in right){
			if (right[j][rowIdFieldName] == oldData[rowIdFieldName]){
				newData = right[j];
				break;
			}			
		}
	
		if (newData == undefined){
			if (onDeleteElement != null){
				onDeleteElement(oldData, i, additionalEventArgs);
			}
			deltaSummary.deleted[deltaSummary.deleted.length] = {
				data: oldData,
				index: i
			};
		}		
	}
	
	return deltaSummary;
}

//------------------------------------------------------------------------------
function isDeltaEmpty(delta){
	if (delta.created.length > 0){
		return false;
	}
	if (delta.deleted.length > 0){
		return false;
	}
	if (delta.modified.length > 0){
		return false;
	}
	return true;
}
