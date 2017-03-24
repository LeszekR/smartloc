<?php

//------------------------------------------------------------------------------
//echo generateSmartlocApiKey();

//------------------------------------------------------------------------------
function getPasswordCharacterSet() {
    return '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz~!@#$%^&*=+|?,';
}

//------------------------------------------------------------------------------
// klucze będą wysyłane przez telefon w ramach naszych porotokołów, dlatego nie mogę używać znaków ^ oraz *
function generateSmartlocApiKey() { 
    $configuration = array(
        'minLength' => 20,
        'characterGroups' => array(
            array(
                'minQuantity' => 1,
                'characters' => '[a-zA-Z]'
            ),
            array(
                'minQuantity' => 1,
                'characters' => '[0-9]'
            ),
            array(
                'minQuantity' => 1,
                'characters' => '[^^*a-zA-Z0-9]'
            ),
            array(
                'minQuantity' => 0,
                'characters' => '[^^*]'
            ),
        )
    );

    return generatePassword($configuration);
}

//------------------------------------------------------------------------------
function generateUserPassword() {
    $configuration = array(
        'minLength' => 8,
        'characterGroups' => array(
            array(
                'minQuantity' => 1,
                'characters' => '[a-zA-Z]'
            ),
            array(
                'minQuantity' => 1,
                'characters' => '[0-9]'
            ),
            array(
                'minQuantity' => 1,
                'characters' => '[^a-zA-Z0-9]'
            ),
            array(
                'minQuantity' => 0,
                'characters' => '.'
            ),
        )
    );

    return generatePassword($configuration);
}

//------------------------------------------------------------------------------
function generatePassword($configuration) {
    $characterSet = getPasswordCharacterSet();

    $passwordParts = array();

    // Parse character sets
    foreach ($configuration['characterGroups'] as $k => $group) {
        if (!isset($group['charactersList'])) {
            $configuration['characterGroups'][$k]['charactersList'] = 
                    getCharactersMatching($characterSet, $group['characters']);
        }
    }

    // Minimum quantities
    foreach ($configuration['characterGroups'] as $group) {
        for ($i = 0; $i < $group['minQuantity']; $i++) {
            $passwordParts[] = $group['charactersList'];
        }
    }

    // Other characters
    for ($i = count($passwordParts); $i < $configuration['minLength']; $i++) {
        $group = rand(0, count($configuration['characterGroups']) - 1);
        $passwordParts[] = $configuration['characterGroups'][$group]['charactersList'];
    }

    // Shuffle
    shuffle($passwordParts);

    // Choose one character from set for each character
    $result = '';
    foreach ($passwordParts as $part) {
        $index = rand(0, strlen($part) - 1);
        $result .= $part[$index];
    }
    return $result;
}

//------------------------------------------------------------------------------
function getCharactersMatching($characterSet, $regex) {
    $result = '';
    preg_match_all('/' . $regex . '/', $characterSet, $matches);

    foreach ($matches[0] as $match) {
        $result .= $match;
    }
    return $result;
}
