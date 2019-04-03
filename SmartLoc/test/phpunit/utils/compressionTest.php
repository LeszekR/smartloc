<?php

declare(strict_types = 1);

use PHPUnit\Framework\TestCase;

require __DIR__ . '/../../../src/php/utils/compression.php';

/**
 * Tests module compression.php
 * Tests all cases of location coordinate correctness check
 * @author Leszek
 */
class CompressionTest extends TestCase {

    public function testCoordEmpty() {
        $result = checkCoord('');
        $this->assertContains('has empty coordinate', $result);
    }

    public function testCoordTooShort() {
        $result = checkCoord('8');
        $this->assertContains('is too short', $result);

        $result = checkCoord('012');
        $this->assertContains('is too short', $result);

        $result = checkCoord('1512');
        $this->assertContains('is too short', $result);

        $result = checkCoord('0000');
        $this->assertContains('is too short', $result);
    }

    public function testCoordTooLong() {
        $result = checkCoord('28512456');
        $this->assertContains('is too long', $result);

        $result = checkCoord('00000000');
        $this->assertContains('is too long', $result);

        $result = checkCoord('00000000123');
        $this->assertContains('is too long', $result);
    }

    public function testCoordIsOk() {
        $result = checkCoord('01234');
        $this->assertEmpty($result);

        $result = checkCoord('200000');
        $this->assertEmpty($result);

        $result = checkCoord('1800002');
        $this->assertEmpty($result);
    }


    public function positionsProvider($type) {
        switch ($type) {
            case 'empty_src':
                return [];
            case 'empty_result':
                return '';

            case 'one_src':
                return ['15542676','185587','543354'];
            case 'one_result':
                return ' | 15542676,185587,543354';

            case 'two_src':
                return ['15542111','185100','543100','15542222','185200','543200'];
            case 'two_result':
                return  ' | 15542111,185100,543100 | 15542222,185200,543200';

            case 'multi_src':
                return ['15542111','185100','543100',
                    '15542222','185200','543200',
                    '15542333','185300','543300',
                    '15542444','185400','543400'];
            case 'multi_result':
                return  ' | 15542111,185100,543100'
                . ' | 15542222,185200,543200'
                . ' | 15542333,185300,543300'
                . ' | 15542444,185400,543400';
        }
    }
    public function testPrintMsgArray_EmptyArr() {
        $src = $this->positionsProvider('empty_src');
        $okResult = $this->positionsProvider('empty_result');
        $result = printMsgArray($src);
        $this->assertEquals($okResult, $result);
    }
    public function testPrintMsgArray_OneElement() {
        $src = $this->positionsProvider('one_src');
        $okResult = $this->positionsProvider('one_result');
        $result = printMsgArray($src);
        $this->assertEquals($okResult, $result);
    }
    public function testPrintMsgArray_TwoElements() {
        $src = $this->positionsProvider('two_src');
        $okResult = $this->positionsProvider('two_result');
        $result = printMsgArray($src);
        $this->assertEquals($okResult, $result);
    }
    public function testPrintMsgArray_MultiElement() {
        $src = $this->positionsProvider('multi_src');
        $okResult = $this->positionsProvider('multi_result');
        $result = printMsgArray($src);
        $this->assertEquals($okResult, $result);
    }
}
