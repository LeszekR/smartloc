<?php

$jezyk = null;

if (isset($_GET['jezyk']) && !empty($_GET['jezyk']))
    $jezyk = htmlspecialchars($_GET['jezyk']);

if ($jezyk == null && isset($_SERVER['HTTP_ACCEPT_LANGUAGE']) && !empty($_SERVER['HTTP_ACCEPT_LANGUAGE']))
    $jezyk = explode(',', htmlspecialchars($_SERVER['HTTP_ACCEPT_LANGUAGE']))[0];
    $jezyk = explode('-', $jezyk)[0];
	$jezyk = strtolower($jezyk);

if ($jezyk == null)
    $jezyk = 'pl';

echo file_get_contents('..\dane\json\0000_slownik_' . $jezyk . '.json');
