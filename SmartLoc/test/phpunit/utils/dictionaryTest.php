<?php

declare(strict_types = 1);

use PHPUnit\Framework\TestCase;

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
//require $ROOT . '/php/database/database_simple_requests.php';
require __DIR__ . '/../../../src/php/utils/dictionary.php';

/**
 * Tests module dictionary.php
 *
 * @author Leszek
 */
class DictionaryTest extends TestCase {

    public function languageProvider() {
        return array(
            array(null, 'pl'),
            array('pl', 'pl'),
            array('en', 'en'),
            array('de', 'en'),
            array('XXXX', 'en'),
        );
    }

    /**
     * Tests all cases of language passed directly to dajJezyk()
     */
    public function testDajJezyk() {
        $data = $this->languageProvider();
        foreach ($data as $httpLang) {
            $result = dajJezyk($httpLang[0]);
            $this->assertEquals($httpLang[1], $result);
        }
    }

}
