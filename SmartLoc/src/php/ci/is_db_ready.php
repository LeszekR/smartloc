<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_engine.php';

echo BazaPg::isDbReady();

